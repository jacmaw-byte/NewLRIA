package org.game.server.client;

import org.game.Time;
import org.game.chunkManager.client.ClientChunkManager;
import org.game.player.client.ClientPlayer;
import org.game.player.client.PlayerController;
import org.game.player.common.PlayerData;
import org.game.server.server.Server;

import java.util.UUID;

class ClientSimulation {
    private final ClientPlayer player;
    private final PlayerController controller;

    ClientSimulation(ClientChunkManager chunk_manager) {
        player = new ClientPlayer(chunk_manager);
        controller = new PlayerController();
    }

    /** Applies the server correction (if any) and advances the local player one frame. */
    void update(PlayerData correction, Server server, UUID id) {
        if (correction != null)
            player.correct(correction);

        // Read the input once so every system sees the same snapshot
        var input = controller.get_input();

        player.update();
        server.receive_inputs(id, input);
        player.tick(input, Time.delta_time);

        server.receive_player_data(id, player.get_data());
    }

    ClientPlayer get_player() { return player; }

    void destroy() { player.destroy(); }
}