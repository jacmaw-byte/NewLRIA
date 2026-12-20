package org.game.chunkManager.server;

import org.game.terrain.NoiseManager;

import java.util.HashMap;

import static org.Constants.CHUNK_SIZE;

public class HeightMap {
    // Divided into sections each one chunk long
    public HashMap<Integer, float[]> height_map = new HashMap<>();
    private NoiseManager noise_manager;

    HeightMap(NoiseManager noise_manager) {
        this.noise_manager = noise_manager;
    }

    public void generate_height(int section_x) {
        // Skip if already done
        if (height_map.containsKey(section_x)) return;

        float[] heights = new float[CHUNK_SIZE];

        for (int x = 0; x < CHUNK_SIZE; x++) {
            int world_x = x + section_x * CHUNK_SIZE;
            float height = (float)Math.floor(noise_manager.get_terrain_noise().GetNoise((world_x) * 0.2f, 1) * 70.0f);

            heights[x] = height;
        }

        height_map.put(section_x, heights);
    }

    public float get_height(int x) {
        int section_x = (int) Math.floor((float)x / CHUNK_SIZE);
        int local_x = x - section_x * CHUNK_SIZE;

        return height_map.get(section_x)[local_x];
    }

    public float[] get_section(int section_x) {
        return height_map.get(section_x);
    }
}
