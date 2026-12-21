package org.game.server.client;

import org.game.chunkManager.client.ClientChunkManager;
import org.game.chunkManager.server.ChunkData;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.PlayerData;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/** Data handed over by the server thread, consumed on the render thread. */
class ClientInbox {
    private final AtomicReference<PlayerData> player_correction = new AtomicReference<>();
    private final AtomicReference<ArrayList<MultiplayerPlayer>> players = new AtomicReference<>();

    // Concurrent set: written from the network thread, read from the render thread
    private final Set<Vector2i> chunk_positions = ConcurrentHashMap.newKeySet();
    private final Queue<ChunkData> chunks = new ConcurrentLinkedQueue<>();
    private final Set<Vector2i> chunk_update_positions = ConcurrentHashMap.newKeySet();
    private final Queue<ChunkData> chunk_updates = new ConcurrentLinkedQueue<>();

    // ---- Called from network threads ----

    void receive_chunk(ChunkData chunk) {
        if (chunk_positions.add(new Vector2i(chunk.position())))
            chunks.add(chunk);
    }

    void receive_chunk_update(ChunkData chunk) {
        if (chunk_update_positions.add(new Vector2i(chunk.position())))
            chunk_updates.add(chunk);
    }

    void receive_player_data(PlayerData data) {
        player_correction.set(data);
    }

    void receive_players(ArrayList<MultiplayerPlayer> received) {
        players.set(new ArrayList<>(received)); // copy
    }

    // ---- Called from the render thread ----

    PlayerData take_player_correction() {
        return player_correction.getAndSet(null);
    }

    ArrayList<MultiplayerPlayer> take_players() {
        return players.getAndSet(null);
    }

    void deliver_chunks(ClientChunkManager chunk_manager) {
        while (chunk_manager.can_accept_chunk()) {
            ChunkData chunk_data = chunks.poll();
            if (chunk_data == null) break;

            chunk_positions.remove(chunk_data.position());
            chunk_manager.receive_chunk(chunk_data);
        }
    }

    void deliver_chunk_updates(ClientChunkManager chunk_manager) {
        while (chunk_manager.can_accept_chunk()) {
            ChunkData chunk_data = chunk_updates.poll();
            if (chunk_data == null) break;

            chunk_update_positions.remove(chunk_data.position());
            chunk_manager.update_chunk(chunk_data);
        }
    }

    void clear() {
        player_correction.set(null);
        players.set(null);
        chunks.clear();
        chunk_positions.clear();
    }
}