package org.game.chunkManager.client;

import org.game.cell.Cell;
import org.game.chunkManager.server.ChunkData;
import org.game.server.client.Client;
import org.joml.Vector2f;
import org.joml.Vector2i;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.Constants.CHUNK_SIZE;

public class ClientChunkManager {
    private Client client;

    private int chunks_processed_this_frame = 0;
    private static final int CHUNK_THROTTLE = 4;
    private static final int UNLOAD_DISTANCE = 2;
    private static final int UNLOAD_DISTANCE_SQUARED = UNLOAD_DISTANCE * UNLOAD_DISTANCE;

    // This is so that chunks are only requested per tick
    private final Queue<Vector2i> queued_requests = new ConcurrentLinkedQueue<>();
    private final Set<Vector2i> requested = new HashSet<>();

    private ConcurrentHashMap<Vector2i, ClientChunk> chunk_map = new ConcurrentHashMap<>();

    public ClientChunkManager(Client client){
        this.client = client;
    }

    public ClientChunk request_chunk(Vector2i position){
        ClientChunk existing = chunk_map.get(position);
        if (existing != null) return existing;

        if (requested.add(new Vector2i(position)))
            queued_requests.add(new Vector2i(position));

        return null;
    }

    public boolean can_accept_chunk() {
        return chunks_processed_this_frame < CHUNK_THROTTLE;
    }

    public void unload_chunk(Vector2i position){
        chunk_map.remove(position);
    }

    public void unload_chunks() {
        for(Vector2i position : chunk_map.keySet()){
            Vector2f camera_position = client.get_player().get_camera().get_position();

            float direction_from_player_x = position.x - camera_position.x;
            float direction_from_player_y = position.y - camera_position.y;

            /* Use UNLOAD_DISTANCE_SQUARED because a^2 + b^2 = c^2.
               So by squaring unload distance, we save a square root operation */

            if (Math.abs(direction_from_player_x * direction_from_player_x
                    + direction_from_player_y * direction_from_player_y) >= UNLOAD_DISTANCE_SQUARED) {
                unload_chunk(position);
            }
        }
    }

    public void send_requests() {
        Vector2i request;

        while ((request = queued_requests.poll()) != null) {
            client.get_server().request_chunk(client.get_id(), request);
        }
    }

    public void receive_chunk(ChunkData data){
        Vector2i key = new Vector2i(data.position());
        requested.remove(key);

        // ignore duplicate replies
        if (chunk_map.containsKey(key)) return;

        chunk_map.put(key, new ClientChunk(this, data));
        chunks_processed_this_frame++;
    }

    public void update_chunk(ChunkData data){

        if (chunk_map.containsKey(data.position())) {
            ClientChunk chunk = chunk_map.get(data.position());
            chunk.update_data(data);
        }
    }

    public Cell get_cell(int x, int y){
        int chunk_x = (int)Math.floor((float)x / CHUNK_SIZE);
        int chunk_y = (int)Math.floor((float)y / CHUNK_SIZE);

        ClientChunk chunk = chunk_map.get(new Vector2i(chunk_x, chunk_y));

        if (chunk == null)
            return null;

        int local_x = x - chunk.get_world_position().x;
        int local_y = y - chunk.get_world_position().y;

        return chunk.get_foreground_cell(local_x, local_y);
    }

    public void reset_chunk_throttle() {
        chunks_processed_this_frame = 0;
    }
}
