package org.game.chunkManager.server;

import org.game.cell.CellID;
import org.game.server.server.HostServer;
import org.joml.Vector2f;
import org.joml.Vector2i;

import java.util.HashMap;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.Constants.*;

public class ServerChunkManager {
    public static Vector2i render_distance_dimensions;

    public HashMap<Vector2i, ServerChunk> chunks;
    private HeightMap height_map;

    private HostServer server;

    public ServerChunk get_chunk(Vector2i position){
        return chunks.get(position);
    }
    public HostServer get_server() { return server; }

    private final Queue<ServerChunk> dirty_chunks = new ConcurrentLinkedQueue<>();
    private final Set<Vector2i> dirty_chunk_positions = ConcurrentHashMap.newKeySet();

    public ServerChunkManager(HostServer server){
        chunks = new HashMap<>();
        render_distance_dimensions = new Vector2i(
                (int)Math.ceil(GRID_WIDTH / (float)CHUNK_SIZE) + 1,
                (int)Math.ceil(GRID_HEIGHT / (float)CHUNK_SIZE) + 1
        ); // Add padding so that remote player's don't see a seam in the chunk generation
        this.server = server;

        height_map = new HeightMap(server.get_noise_manager());
    }

    private static final int MAX_CHUNK_A_FRAME = 1;

    public void generate_chunks_around_player(Vector2f camera_position){
        int player_chunk_x = (int)Math.floor(camera_position.x / CHUNK_SIZE);
        int player_chunk_y = (int)Math.floor(camera_position.y / CHUNK_SIZE);

        int chunk_generated_this_frame = 0;
        for (int x = -render_distance_dimensions.x; x < render_distance_dimensions.x + 1; x++) {
            for (int y = -render_distance_dimensions.y; y < render_distance_dimensions.y; y++) {
                Vector2i chunk_pos = new Vector2i(
                        player_chunk_x + x,
                        player_chunk_y + y
                );

                // Don't generate chunks that exist
                if (chunks.containsKey(chunk_pos)){
                    continue;
                }

                height_map.generate_height(chunk_pos.x);

                ServerChunk chunk = new ServerChunk(chunk_pos, this);

                chunks.put(chunk_pos, chunk);

                server.get_structure_manager().generate_trees_from_chunk(chunk_pos.x);

                if (chunk_generated_this_frame == MAX_CHUNK_A_FRAME)
                    // Throttle chunks to prevent lag
                    return;

                chunk_generated_this_frame++;
            }
        }
    }

    public ServerChunk request_chunk(Vector2i position){
        return chunks.getOrDefault(position, null);
    }

    public ServerChunk get_chunk_from_world(int x, int y) {
        int chunk_x = Math.floorDiv(x, CHUNK_SIZE);
        int chunk_y = Math.floorDiv(y, CHUNK_SIZE);

        return chunks.get(new Vector2i(chunk_x, chunk_y));
    }

    public CellID get_foreground_cell(int x, int y){
        ServerChunk chunk = get_chunk_from_world(x, y);

        if (chunk == null)
            return null;

        int local_x = x - chunk.get_world_position().x;
        int local_y = y - chunk.get_world_position().y;

        return chunk.get_foreground_cell(local_x, local_y);
    }

    public CellID get_foreground_cell(Vector2i position){
        ServerChunk chunk = get_chunk_from_world(position.x, position.y);

        if (chunk == null)
            return null;

        int local_x = position.x - chunk.get_world_position().x;
        int local_y = position.y - chunk.get_world_position().y;

        return chunk.get_foreground_cell(local_x, local_y);
    }

    public boolean set_foreground_cell(int x, int y, CellID cell) {
        ServerChunk chunk = get_chunk_from_world(x, y);

        if (chunk == null)
            return false;

        int local_x = x - chunk.get_world_position().x;
        int local_y = y - chunk.get_world_position().y;

        chunk.set_foreground_cell(local_x, local_y, cell);

        add_dirty_chunk(chunk);

        return true;
    }

    public boolean set_foreground_cell(Vector2i position, CellID cell) {
        ServerChunk chunk = get_chunk_from_world(position.x, position.y);

        if (chunk == null)
            return false;

        int local_x = position.x - chunk.get_world_position().x;
        int local_y = position.y - chunk.get_world_position().y;

        chunk.set_foreground_cell(local_x, local_y, cell);

        add_dirty_chunk(chunk);

        return true;
    }

    public CellID get_background_cell(int x, int y){
        ServerChunk chunk = get_chunk_from_world(x, y);

        if (chunk == null)
            return null;

        int local_x = x - chunk.get_world_position().x;
        int local_y = y - chunk.get_world_position().y;

        return chunk.get_background_cell(local_x, local_y);
    }

    public CellID get_background_cell(Vector2i position){
        ServerChunk chunk = get_chunk_from_world(position.x, position.y);

        if (chunk == null)
            return null;

        int local_x = position.x - chunk.get_world_position().x;
        int local_y = position.y - chunk.get_world_position().y;

        return chunk.get_background_cell(local_x, local_y);
    }

    public boolean set_background_cell(int x, int y, CellID cell) {
        ServerChunk chunk = get_chunk_from_world(x, y);

        if (chunk == null)
            return false;

        int local_x = x - chunk.get_world_position().x;
        int local_y = y - chunk.get_world_position().y;

        chunk.set_background_cell(local_x, local_y, cell);

        add_dirty_chunk(chunk);

        return true;
    }

    public boolean set_background_cell(Vector2i position, CellID cell) {
        ServerChunk chunk = get_chunk_from_world(position.x, position.y);

        if (chunk == null)
            return false;

        int local_x = position.x - chunk.get_world_position().x;
        int local_y = position.y - chunk.get_world_position().y;

        chunk.set_background_cell(local_x, local_y, cell);

        add_dirty_chunk(chunk);

        return true;
    }

    private void add_dirty_chunk(ServerChunk chunk) {
        if (dirty_chunk_positions.add(new Vector2i(chunk.get_chunk_position())))
            dirty_chunks.add(chunk);
    }

    public float get_height(int x) {
        return height_map.get_height(x);
    }

    public float[] get_height_section(int section_x) {
        return height_map.get_section(section_x);
    }

    public ServerChunk poll_dirty_chunk() {
        ServerChunk chunk = dirty_chunks.poll();

        if (chunk != null)
            dirty_chunk_positions.remove(chunk.get_chunk_position());

        return chunk;
    }
}
