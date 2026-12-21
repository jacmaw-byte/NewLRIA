package org.game.chunkManager.server;

import org.game.cell.CellID;
import org.joml.Vector2i;

import java.io.Serializable;

public record ChunkData(
        CellID[] foreground_cells,
        CellID[] background_cells,
        Vector2i position
) implements Serializable {
}
