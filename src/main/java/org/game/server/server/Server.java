package org.game.server.server;

import org.game.player.common.PlayerData;
import org.game.player.common.PlayerInput;
import org.joml.Vector2i;

import java.util.UUID;

// This is here so any outside clients will be able to use a remote connection class the same as the host client
public interface Server {
    void receive_inputs(UUID client_id, PlayerInput input);
    void request_chunk(UUID client_id, Vector2i position);
    void receive_player_data(UUID client_id, PlayerData data);

    void stop();
}
