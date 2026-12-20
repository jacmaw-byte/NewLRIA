package org.game.chunkManager.server.structureManager;

import org.game.cell.CellID;
import org.joml.Vector2i;

import java.util.HashMap;

public class Tree extends Structure {

    public Tree(Vector2i origin) {
        super(origin);
        cell_map = new HashMap<>();

        generate();
    }

    private void bresenham(Vector2i pos0, Vector2i pos1, int radius) {
        int dx = pos1.x - pos0.x;
        int dy = pos1.y - pos0.y;

        int step = Math.max(Math.abs(dx), Math.abs(dy));
        if (step != 0) {
            float step_x = dx / (float) step;
            float step_y = dy / (float) step;

            for (int i = 1; i <= step; i++) {
                Vector2i pos = new Vector2i(Math.round(pos0.x + step_x * i), Math.round(pos0.y + step_y * i));
                draw_circle(pos, radius, CellID.WOOD_BARK);
            }
        }
    }

    public void generate() {
        bresenham(new Vector2i(0,0), new Vector2i(0,3), 50);

        generate_aabb();
    }
}
