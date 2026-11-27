package org.game.server.client;

import org.game.Time;
import org.game.chunkManager.server.ChunkData;
import org.game.chunkManager.client.ClientChunkManager;
import org.game.globalStats.StatManager;
import org.game.player.client.ClientPlayer;
import org.game.player.client.PlayerController;
import org.game.player.client.PlayerRenderer;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.MultiplayerPlayerClientSide;
import org.game.player.common.PlayerData;
import org.game.scheisseRenderer.UI.menus.MenuType;
import org.game.scheisseRenderer.image.SpriteCPU;
import org.game.scheisseRenderer.mainRenderer.CellRenderer;
import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.game.scheisseRenderer.multiplayer.OtherPlayerRenderer;
import org.game.server.server.Server;
import org.joml.Vector2i;
import org.main.Main;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicReference;

public class Client {
    private UUID id;
    private volatile boolean connected = false;
    private volatile boolean destroyed = false;
    private Server server;

    private ClientPlayer player;
    private PlayerController player_controller;
    private PlayerRenderer player_renderer;
    private CellRenderer cell_renderer;
    private OtherPlayerRenderer multiplayer_renderer;

    private ClientChunkManager chunk_manager;

    // We need these to make sure that the data is processed on a different thread from the server
    private final AtomicReference<PlayerData> pending_player_data = new AtomicReference<>();
    private final Map<UUID, MultiplayerPlayerClientSide> other_players = new HashMap<>();
    private final AtomicReference<ArrayList<MultiplayerPlayer>> pending_players = new AtomicReference<>();

    private final HashSet<Vector2i> chunks_pending = new HashSet<>();
    private final Queue<ChunkData> pending_chunks = new ConcurrentLinkedQueue<>();

    public Client(Server server){
        this.server = server;

        chunk_manager = new ClientChunkManager(this);

        player = new ClientPlayer(chunk_manager);
        player_controller = new PlayerController();
        player_renderer = new PlayerRenderer(player, MainRenderer.get_instance().get_screen().get_texture());
        multiplayer_renderer = new OtherPlayerRenderer(new SpriteCPU(player.get_sprite()), MainRenderer.get_instance().get_screen().get_texture(), player.get_camera());

        cell_renderer = new CellRenderer(this);
    }

    private void poll_chunks(){
        while (chunk_manager.can_accept_chunk()) {
            ChunkData chunk = pending_chunks.poll();
            if (chunk == null)
                break;

            chunks_pending.remove(chunk.position());
            chunk_manager.receive_chunk(chunk);
        }
    }

    private void game_loop(){
        if (destroyed) return;
        try {
            chunk_manager.reset_chunk_throttle();
            poll_chunks();

            if (connected){
                PlayerData correction = pending_player_data.getAndSet(null);

                if (correction != null)
                    player.update(correction);


                multiplayer_renderer.set_players(other_players.values().stream().toList());

                server.receive_inputs(id, player_controller.get_input());

                player.tick(player_controller.get_input(), Time.delta_time);

                Main.ui.update();

                server.receive_player_data(id, player.get_data());
                apply_pending_players();

                player.get_camera().set_chunks_in_view();
                chunk_manager.get_buffer_chunks();

                cell_renderer.render_cells();

                player_renderer.draw();
                multiplayer_renderer.draw();
                MainRenderer.get_instance().get_screen().draw(MainRenderer.get_instance().get_lighting_handler());
                Main.ui.get_ui().draw_ui();

                player.get_camera().clear_chunks_in_view();
            }
        } catch (Throwable t) {
            t.printStackTrace();
            throw t;
        }

    }

    public void start(){
        MainRenderer.get_instance().set_render_loop(this::game_loop);
    }

    public void connect(UUID id) {
        connected = true;
        this.id = id;
    }

    public void server_tick() {
        server.receive_player_data(id, player.get_data());
        chunk_manager.send_requests();
    }

    public void receive_chunk(ChunkData chunk){
        System.out.println("Adding chunk to pending queue x: " + chunk.position().x + " y: "  + chunk.position().y);
        if (!chunks_pending.contains(chunk.position())){
            chunks_pending.add(new Vector2i(chunk.position()));
            pending_chunks.add(chunk);
        }
    }

    public void receive_player_data(PlayerData data) {
        pending_player_data.set(data);
    }

    public void receive_players(ArrayList<MultiplayerPlayer> received_players) {
        // copy
        pending_players.set(new ArrayList<>(received_players));
    }

    private void apply_pending_players() {
        ArrayList<MultiplayerPlayer> received = pending_players.getAndSet(null);
        if (received == null) return;

        Set<UUID> active_players = new HashSet<>();
        for (MultiplayerPlayer other_player : received) {
            UUID uuid = other_player.uuid();
            active_players.add(uuid);

            MultiplayerPlayerClientSide existing = other_players.get(uuid);
            if (existing != null) {
                existing.last_position.set(existing.player.position());
                existing.player = other_player;
                existing.time_since_update = 0;
            } else {
                other_players.put(uuid, new MultiplayerPlayerClientSide(other_player));
            }
        }
        other_players.keySet().retainAll(active_players);
    }

    public void destroy() {
        if (destroyed) return;

        // Destroy player resources
        player.destroy();

        // Clear pending data
        pending_player_data.set(null);
        pending_players.set(null);
        pending_chunks.clear();
        chunks_pending.clear();

        // Clear multiplayer players
        other_players.clear();

        // Stop rendering this client
        MainRenderer.get_instance().set_render_loop(Main::ui_render_loop);
        Main.client = null;

        destroyed = true;

        Main.ui.open_root(MenuType.START);
    }

    public void disconnect() {
        if (!connected) return;

        connected = false;

        // Stop the server / networking
        server.stop();

        destroy();
    }

    public UUID get_id(){ return id; }
    public ClientPlayer get_player() { return player; }
    public Server get_server() { return server; }
    public ClientChunkManager get_chunk_manager() { return chunk_manager; }
}
