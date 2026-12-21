package org.game.server.requests;

import org.game.player.common.PlayerData;

import java.io.Serializable;
import java.util.UUID;

public record PlayerDataRequest(
        UUID client_id,
        PlayerData data
) implements Serializable {}
