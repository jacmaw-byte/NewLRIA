package org.game.chunkManager.server.structureManager;

import org.game.cell.CellID;
import org.game.chunkManager.server.ServerChunkManager;
import org.game.terrain.OtherNoise;
import org.joml.Vector2i;

import java.util.*;

import static org.Constants.CHUNK_SIZE;

public class StructureManager {
    private final Queue<Structure> structure_stamp_queue = new LinkedList<>();
    private final Queue<Structure> structure_limbo_queue = new LinkedList<>();

    private final HashSet<Integer> chunks_with_trees_loaded = new HashSet<>();

    protected final List<Structure> structures = new ArrayList<>();

    private ServerChunkManager chunk_manager;

    public StructureManager(ServerChunkManager chunk_manager) {
        this.chunk_manager = chunk_manager;
    }

    public void queue_structure(Structure structure) {
        if (!structure.can_overlap) {
            for (Structure checking_structure : structures) {
                // Don't queue the structure if it overlaps
                if (checking_structure.get_world_aabb().intersects(structure.get_world_aabb())) {
                    return;
                }
            }
        }

        structure_stamp_queue.add(structure);
        structures.add(structure);
    }

    private boolean structure_stampable(Structure structure) {
        for (Vector2i local : structure.foreground_cell_map.keySet()) {
            if (chunk_manager.get_foreground_cell(new Vector2i(local).add(structure.get_origin())) == null)
                return false;
        }
        for (Vector2i local : structure.background_cell_map.keySet()) {
            if (chunk_manager.get_background_cell(new Vector2i(local).add(structure.get_origin())) == null)
                return false;
        }
        return true;
    }

    private void stamp_structure(Structure structure) {
        for (var pair : structure.foreground_cell_map.entrySet()) {
            CellID cell = pair.getValue();
            // Copy to ensure the one in the hashmap's immutability
            Vector2i position = new Vector2i(pair.getKey()).add(structure.get_origin());

            // If the strucutre isn't in front, only draw cell if the cell it will occupy is free
            if (structure.in_front || chunk_manager.get_foreground_cell(position) == CellID.AIR) {
                chunk_manager.set_foreground_cell(position, cell);
            }
        }

        for (var pair : structure.background_cell_map.entrySet()) {
            CellID cell = pair.getValue();
            // Copy to ensure the one in the hashmap's immutability
            Vector2i position = new Vector2i(pair.getKey()).add(structure.get_origin());

            // If the strucutre isn't in front, only draw cell if the cell it will occupy is free
            if (structure.in_front || chunk_manager.get_background_cell(position) == CellID.AIR) {
                chunk_manager.set_background_cell(position, cell);
            }
        }
    }

    private void poll_queued_structures() {
        Structure structure;

        while ((structure = structure_stamp_queue.poll()) != null) {
            if (structure_stampable(structure)) {
                stamp_structure(structure);
            }
            else {
                structure_limbo_queue.add(structure);
            }
        }
    }

    private void poll_limbo_structures() {
        int size = structure_limbo_queue.size();

        for (int i = 0; i < size; i++) {
            Structure structure = structure_limbo_queue.poll();

            if (structure_stampable(structure)) {
                stamp_structure(structure);
            } else {
                structure_limbo_queue.add(structure);
            }
        }
    }

    public void generate_trees_from_chunk(int chunk_x) {
        if (chunks_with_trees_loaded.contains(chunk_x)) {
            return;
        }

        int number_of_trees = OtherNoise.get_white_noise(0, 4, chunk_x, 0);

        if (number_of_trees == 0) {
            return;
        }

        int x = chunk_x * CHUNK_SIZE;

        chunks_with_trees_loaded.add(chunk_x);

        for (int i = 0; i < number_of_trees; i++) {
            if (x - chunk_x * CHUNK_SIZE >= CHUNK_SIZE)
                break;

            int y = (int)Math.floor(chunk_manager.get_height(x));

            generate_tree(new Vector2i(x, y));

            // Increase x by a random amount to spawn a new tree
            x += OtherNoise.get_white_noise(10, CHUNK_SIZE / number_of_trees, x, y);
        }
    }

    public void generate_tree(Vector2i position) {
        Structure tree = new Tree(position);

        queue_structure(tree);
    }

    public void tick() {
        poll_queued_structures();
        poll_limbo_structures();
    }

}
