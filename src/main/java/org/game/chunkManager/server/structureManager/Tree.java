package org.game.chunkManager.server.structureManager;

import org.game.cell.CellID;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class Tree extends Structure {
    private static final int MIN_HEIGHT = 60;
    private static final int MAX_HEIGHT = 110;
    private static final int ROOT_DEPTH = 2; // Sink the trunk into the ground so it doesn't float

    private record LeafBlob(Vector2i center, int radius) {}

    private final int height;          // Trunk height in foreground_cells
    private final Random random;
    private final List<LeafBlob> leaf_blobs = new ArrayList<>();

    private float sway_phase;
    private float sway_amplitude;

    public int get_tree_height() { return height; }

    // Random height
    public Tree(Vector2i origin) {
        this(origin, 0);
    }

    // height <= 0 means pick a random height from the origin
    public Tree(Vector2i origin, int height) {
        super(origin);

        // Seed from the origin so the same position always grows the same tree
        random = new Random(origin.x * 73856093L ^ origin.y * 19349663L);

        this.height = height > 0 ? height : MIN_HEIGHT + random.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);

        generate();
        // Make it not destroy the terrain it generates on top of
        in_front = false;
        can_overlap = false;
    }

    private int trunk_radius_at(int y) {
        float t = Math.max(0, y) / (float) height;
        float base = Math.max(2, height / 12f);
        float top = Math.max(1, base * 0.3f);
        return Math.round(base + (top - base) * t);
    }

    private int trunk_x_at(int y) {
        float t = Math.max(0, y) / (float) height;
        // Sway grows with height so the base stays straight
        return Math.round((float) Math.sin(y * 0.05f + sway_phase) * sway_amplitude * t);
    }

    private void draw_trunk() {
        for (int y = -ROOT_DEPTH; y <= height; y++) {
            draw_circle_background(new Vector2i(trunk_x_at(y), y), trunk_radius_at(y), CellID.WOOD_BARK);
        }
    }

    // Tapered line of wood between two points
    private void draw_branch_line(Vector2i from, Vector2i to, int start_radius, int end_radius) {
        int dx = to.x - from.x;
        int dy = to.y - from.y;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0 : i / (float) steps;
            int x = Math.round(from.x + dx * t);
            int y = Math.round(from.y + dy * t);
            int radius = Math.max(1, Math.round(start_radius + (end_radius - start_radius) * t));

            draw_circle_background(new Vector2i(x, y), radius, CellID.WOOD_BARK);
        }
    }

    private void generate_branch(Vector2i start, int side, int length, int trunk_radius) {
        // 15-55 degrees above horizontal
        double angle = Math.toRadians(15 + random.nextInt(40));

        Vector2i end = new Vector2i(
                start.x + (int) Math.round(side * Math.cos(angle) * length),
                start.y + (int) Math.round(Math.sin(angle) * length)
        );

        draw_branch_line(start, end, Math.max(1, Math.round(trunk_radius * 0.5f)), 1);

        // Leaves at the tip, plus a smaller clump partway along
        int tip_radius = Math.max(3, Math.round(length * 0.45f));
        leaf_blobs.add(new LeafBlob(end, tip_radius));

        Vector2i mid = new Vector2i((start.x + end.x) / 2, (start.y + end.y) / 2);
        leaf_blobs.add(new LeafBlob(mid, Math.max(2, tip_radius / 2)));
    }

    private void generate_branches() {
        int side = random.nextBoolean() ? 1 : -1;
        int y = (int) (height * 0.3f) + random.nextInt(4);

        while (y < height * 0.9f) {
            float t = y / (float) height;
            int length = Math.max(4, (int) (height * (0.12f + random.nextFloat() * 0.15f) * (1.2f - t)));

            generate_branch(new Vector2i(trunk_x_at(y), y), side, length, trunk_radius_at(y));

            // Mostly alternate sides, occasionally put two on the same side
            if (random.nextFloat() < 0.7f) side = -side;

            y += 6 + random.nextInt(8);
        }
    }

    private void generate_crown() {
        Vector2i top = new Vector2i(trunk_x_at(height), height);
        int radius = Math.max(4, Math.round(height * 0.15f));

        leaf_blobs.add(new LeafBlob(new Vector2i(top).add(0, radius / 2), radius));

        // A couple of offset clumps so the crown isn't a perfect circle
        for (int i = 0; i < 2; i++) {
            int offset_x = (random.nextInt(2 * radius + 1)) - radius;
            int offset_y = random.nextInt(radius + 1) - radius / 2;
            leaf_blobs.add(new LeafBlob(new Vector2i(top).add(offset_x, offset_y), Math.round(radius * 0.7f)));
        }
    }

    private void place_leaves() {
        for (LeafBlob blob : leaf_blobs) {
            int r = blob.radius();

            for (int x = -r; x <= r; x++) {
                for (int y = -r; y <= r; y++) {
                    int dist_sq = x * x + y * y;
                    if (dist_sq > r * r) continue;

                    // Ragged edge: foreground_cells near the rim are randomly skipped
                    boolean on_rim = dist_sq > (r * 0.7f) * (r * 0.7f);
                    if (on_rim && random.nextFloat() < 0.35f) continue;

                    // putIfAbsent so leaves never overwrite wood
                    background_cell_map.putIfAbsent(new Vector2i(x, y).add(blob.center()), CellID.LEAF);
                }
            }
        }
    }

    public void generate() {
        sway_phase = random.nextFloat() * (float) (Math.PI * 2);
        sway_amplitude = height * 0.06f;

        draw_trunk();
        generate_branches();
        generate_crown();
        place_leaves(); // Last, so wood always wins

        generate_aabb();
    }
}