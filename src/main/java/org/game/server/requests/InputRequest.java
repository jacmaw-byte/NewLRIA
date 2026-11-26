package org.game.server.requests;

import org.game.player.common.PlayerInput;

import java.io.Serializable;
import java.util.UUID;

public record InputRequest(
        UUID client_id,
        PlayerInput input
) implements Serializable {}