package org.game.server.requests.networkMessages;

import org.game.player.common.PlayerInput;

import java.util.UUID;

public record PlayerInputMessage(
        UUID id,
        PlayerInput input
) implements NetworkMessage {
}
