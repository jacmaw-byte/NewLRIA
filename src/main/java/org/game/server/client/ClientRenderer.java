package org.game.server.client;

import org.game.player.client.ClientPlayer;
import org.game.player.client.PlayerRenderer;
import org.game.scheisseRenderer.image.SpriteCPU;
import org.game.scheisseRenderer.mainRenderer.CellRenderer;
import org.game.scheisseRenderer.mainRenderer.MainRenderer;
import org.game.scheisseRenderer.multiplayer.OtherPlayerRenderer;
import org.game.chunkManager.client.ClientChunkManager;
import org.main.Main;

class ClientRenderer {
    private final ClientPlayer player;
    private final ClientChunkManager chunk_manager;
    private final RemotePlayers remote_players;

    private final PlayerRenderer player_renderer;
    private final OtherPlayerRenderer other_player_renderer;
    private final CellRenderer cell_renderer;

    ClientRenderer(Client client, ClientPlayer player, ClientChunkManager chunk_manager, RemotePlayers remote_players) {
        this.player = player;
        this.chunk_manager = chunk_manager;
        this.remote_players = remote_players;

        MainRenderer main = MainRenderer.get_instance();

        player_renderer = new PlayerRenderer(player, main.get_screen().get_texture());
        other_player_renderer = new OtherPlayerRenderer(
                new SpriteCPU(player.get_sprite()),
                main.get_screen().get_texture(),
                player.get_camera()
        );
        cell_renderer = new CellRenderer(client);
    }

    void render() {
        MainRenderer main = MainRenderer.get_instance();

        other_player_renderer.set_players(remote_players.get_all());

        player.get_camera().set_chunks_in_view();
        try {
            chunk_manager.get_buffer_chunks();

            cell_renderer.render_cells();
            player_renderer.draw();
            other_player_renderer.draw();

            main.get_screen().draw(main.get_lighting_handler());
            Main.ui.get_ui().draw_ui();
        } finally {
            player.get_camera().clear_chunks_in_view();
        }
    }
}