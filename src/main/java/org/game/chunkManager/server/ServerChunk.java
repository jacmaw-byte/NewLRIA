package org.game.chunkManager.server;

import org.game.cell.CellID;
import org.game.cell.Cells;
import org.game.terrain.NoiseManager;

import static org.Constants.*;
import org.joml.Vector2i;

public class ServerChunk {
    private final static int GRASS_HEIGHT_VARIANCE = 1;
    private final static int GRASS_DEPTH = 4;
    private final static float STONE_CHANCE_FACTOR = 0.1f;

    private final static float IRON_ORE_THRESHOLD = 0.99f;

    private final CellID[] foreground_cells = new CellID[CHUNK_SIZE * CHUNK_SIZE];
    private final CellID[] background_cells = new CellID[CHUNK_SIZE * CHUNK_SIZE];

    private final Vector2i chunk_position;
    private Vector2i world_position;

    private final NoiseManager noise_manager;
    private final ServerChunkManager manager;

    public Vector2i get_world_position(){
        return world_position;
    }

    public Vector2i get_chunk_position(){
        return chunk_position;
    }

    public CellID get_foreground_cell(int x, int y) {
        if (x < 0 || x >= CHUNK_SIZE ||
                y < 0 || y >= CHUNK_SIZE) {
            return null;
        }

        return foreground_cells[x * CHUNK_SIZE + y];
    }

    public void set_foreground_cell(int x, int y, CellID cell){
        foreground_cells[x * CHUNK_SIZE + y] = cell;
    }

    public CellID get_background_cell(int x, int y) {
        if (x < 0 || x >= CHUNK_SIZE ||
                y < 0 || y >= CHUNK_SIZE) {
            return null;
        }

        return background_cells[x * CHUNK_SIZE + y];
    }

    public void set_background_cell(int x, int y, CellID cell){
        background_cells[x * CHUNK_SIZE + y] = cell;
    }

    public void generate_data(){
        float[] heights = manager.get_height_section(chunk_position.x);

        for (int x = 0; x < CHUNK_SIZE; x++) {
            int world_x = x + world_position.x;
            int height = (int)Math.floor(heights[x]);

            int grass_height = height - (GRASS_DEPTH + (int)(Math.random() * (((GRASS_DEPTH + GRASS_HEIGHT_VARIANCE) - GRASS_DEPTH) + 1)));

            for (int y = 0; y < CHUNK_SIZE; y++) {
                int world_y = y + world_position.y;

                boolean is_stone = true;
                boolean is_iron = noise_manager.is_iron(world_x, world_y);

                if (world_y > height - 200 && !is_iron){
                    double stone_noise_value = noise_manager.get_stone_noise().GetNoise(world_x, world_y) * 20.0f;

                    float stone_spawn_chance = (float)world_y / 3.0f + 30.0f;
                    is_stone = stone_noise_value > stone_spawn_chance;
                }

                // Determine the cell type based on position
                if (world_y <= height && world_y >= grass_height){
                    set_foreground_cell(x, y, Cells.GRASS.id());
                }
                else if (world_y < height && is_iron){
                    set_foreground_cell(x, y, Cells.IRON.id());
                }
                else if (world_y < height && is_stone){
                    set_foreground_cell(x, y, Cells.STONE.id());
                }
                else if (world_y < height){
                    set_foreground_cell(x, y, Cells.DIRT.id());
                }
                else{
                    set_foreground_cell(x, y, Cells.AIR.id());
                }

                set_background_cell(x, y, Cells.AIR.id());
            }
        }
    }

    public ChunkData encode() {
        return new ChunkData(foreground_cells.clone(), background_cells.clone(), chunk_position);
    }

    public ServerChunk(Vector2i chunk_position, ServerChunkManager manager){
        this.chunk_position = chunk_position;
        world_position = new Vector2i();

        chunk_position.mul(CHUNK_SIZE, world_position);

        noise_manager = manager.get_server().get_noise_manager();
        this.manager = manager;

        generate_data();
    }
}
