package org.game.server.requests.networkMessages;

import java.util.UUID;

public record ConnectMessage(
        UUID id
) implements NetworkMessage {
}
