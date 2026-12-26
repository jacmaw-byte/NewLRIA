package org.game.server.client;

import org.game.Time;
import org.game.chunkManager.client.ClientChunkManager;
import org.game.chunkManager.server.ChunkData;
import org.game.player.client.ClientPlayer;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.PlayerData;
import org.game.scheisseRenderer.UI.menus.MenuType;
import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.game.server.server.Server;
import org.main.Main;

import java.util.ArrayList;
import java.util.UUID;

import static org.Constants.TICK_TIME;

public class Client {
    private UUID id;
    private volatile boolean connected = false;

    private volatile boolean should_destroy = false;
    private volatile boolean should_disconnect = false;

    private volatile boolean destroyed = false;
    private boolean sent_message_to_ui = false; // render thread only

    private final Server server;

    private final ClientChunkManager chunk_manager;
    private final ClientInbox inbox = new ClientInbox();
    private final RemotePlayers remote_players = new RemotePlayers();
    private final ClientSimulation simulation;
    private final ClientRenderer renderer;

    private double accumulator = 0;

    public Client(Server server) {
        this.server = server;

        chunk_manager = new ClientChunkManager(this);
        simulation = new ClientSimulation(chunk_manager);
        renderer = new ClientRenderer(this, simulation.get_player(), chunk_manager, remote_players);
    }

    // ---------------- Frame ----------------

    private void game_loop() {
        if (should_destroy) {
            // Only allow destroying on the main thread because opengl
            destroy();
        }
        if (should_disconnect) {
            // Only allow disconnecting on the main thread because opengl
            disconnect();
        }

        if (destroyed) return;

        accumulator += Math.min(Time.delta_time, 0.25);

        while (accumulator >= TICK_TIME) {
            client_tick();
            accumulator -= TICK_TIME;
        }

        try {
            chunk_manager.reset_chunk_throttle();
            inbox.deliver_chunks(chunk_manager);
            inbox.deliver_chunk_updates(chunk_manager);

            if (!connected) return;

            notify_ui_of_connection();

            remote_players.apply(inbox.take_players());
            simulation.update(inbox.take_player_correction(), server, id);
            Main.ui.update();

            renderer.render();
        } catch (Throwable t) {
            t.printStackTrace();
            throw t;
        }
    }

    // Runs on the render thread, so GL-backed UI (the inventory) can be created here
    private void notify_ui_of_connection() {
        if (sent_message_to_ui) return;

        Main.ui.upon_client_connection(this);
        sent_message_to_ui = true;
    }

    // ---------------- Lifecycle ----------------

    public void start() {
        MainRenderer.get_instance().set_render_loop(this::game_loop);
    }

    public void connect(UUID id) {
        this.id = id;
        connected = true;
    }

    private void disconnect() {
        if (!connected) return;

        Main.ui.upon_client_disconnection(this);

        connected = false;
        server.stop();
        destroy();
    }

    public void enqueue_destroy() {
        should_destroy = true;
    }
    public void enqueue_disconnect() {
        should_disconnect = true;
    }


    private void destroy() {
        if (destroyed) return;

        simulation.destroy();
        inbox.clear();
        remote_players.clear();

        MainRenderer.get_instance().set_render_loop(Main::ui_render_loop);
        Main.client = null;
        destroyed = true;

        Main.ui.open_root(MenuType.START);
    }

    // ---------------- Called by the server / network threads ----------------

    public void server_tick() {
        server.receive_player_data(id, simulation.get_player().get_data());
        chunk_manager.send_requests();
    }

    public void client_tick() {
        chunk_manager.unload_chunks();
    }

    public void receive_chunk(ChunkData chunk) { inbox.receive_chunk(chunk); }
    public void receive_chunk_update(ChunkData chunk) { inbox.receive_chunk_update(chunk); }
    public void receive_player_data(PlayerData data) { inbox.receive_player_data(data); }
    public void receive_players(ArrayList<MultiplayerPlayer> players) { inbox.receive_players(players); }

    // ---------------- Accessors ----------------

    public UUID get_id() { return id; }
    public ClientPlayer get_player() { return simulation.get_player(); }
    public Server get_server() { return server; }
    public ClientChunkManager get_chunk_manager() { return chunk_manager; }
}