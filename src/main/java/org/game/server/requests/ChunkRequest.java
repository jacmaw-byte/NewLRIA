package org.game.server.requests;

import org.joml.Vector2i;

import java.io.Serializable;
import java.util.UUID;

public record ChunkRequest(
    UUID client_id,
    Vector2i position
) implements Serializable {}