package org.game.chunkManager.server.structureManager;

import org.game.cell.CellID;
import org.joml.Vector2i;
import org.types.AABB;

import java.util.HashMap;
import java.util.List;

import static org.Constants.CHUNK_SIZE;

public abstract class Structure {
    private Vector2i origin;

    protected HashMap<Vector2i, CellID> foreground_cell_map = new HashMap<>();
    protected HashMap<Vector2i, CellID> background_cell_map = new HashMap<>();

    public boolean in_front = true;
    public boolean can_overlap = true;

    private AABB aabb;

    public Structure(Vector2i origin) {
        this.origin = origin;
    }

    public Vector2i get_origin() {
        return origin;
    }

    public CellID get_foreground_cell(int x, int y) {
        return foreground_cell_map.get(new Vector2i(x, y));
    }
    public CellID get_background_cell(int x, int y) {
        return background_cell_map.get(new Vector2i(x, y));
    }


    public void generate_aabb() {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (var map : List.of(foreground_cell_map, background_cell_map)) {
            for (Vector2i p : map.keySet()) {
                minX = Math.min(minX, p.x); maxX = Math.max(maxX, p.x);
                minY = Math.min(minY, p.y); maxY = Math.max(maxY, p.y);
            }
        }
        aabb = new AABB(new Vector2i(minX, minY), new Vector2i(maxX, maxY));
    }

    public AABB check_overlap_with_chunk(Vector2i position) {
        AABB chunk_aabb = new AABB(position, CHUNK_SIZE, CHUNK_SIZE);

        return get_world_aabb().intersectional_area(chunk_aabb);
    }

    protected void draw_circle_foreground(Vector2i pos, int radius, CellID cell_id) {
        draw_circle(pos, radius, cell_id, foreground_cell_map);
    }

    protected void draw_circle_background(Vector2i pos, int radius, CellID cell_id) {
        draw_circle(pos, radius, cell_id, background_cell_map);
    }

    private void draw_circle(Vector2i pos, int radius, CellID cell_id, HashMap<Vector2i, CellID> cell_map) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                if (x*x + y*y <= radius*radius) {
                    cell_map.put(new Vector2i(x, y).add(pos), cell_id);
                }
            }
        }
    }

    public AABB get_aabb() { return aabb; }

    public AABB get_world_aabb() {
        return new AABB(
                new Vector2i(aabb.min).add(origin),
                new Vector2i(aabb.max).add(origin)
        );
    }
}
