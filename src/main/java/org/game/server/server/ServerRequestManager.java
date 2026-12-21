package org.game.server.server;

import org.game.chunkManager.server.ServerChunk;
import org.game.chunkManager.server.ServerChunkManager;
import org.game.player.common.PlayerData;
import org.game.player.common.PlayerInput;
import org.game.player.common.PlayerValidator;
import org.game.player.server.ServerPlayer;
import org.game.server.requests.ChunkRequest;
import org.game.server.requests.InputRequest;
import org.game.server.requests.PlayerDataRequest;
import org.game.server.server.clientConnection.ServerClientConnection;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ServerRequestManager {
    private final Map<UUID, ServerClientConnection> clients;
    private final ServerChunkManager chunk_manager;

    // Written by network/client threads, drained by the server thread
    private final Queue<ChunkRequest> pending_chunk_requests = new ConcurrentLinkedQueue<>();
    private final Queue<InputRequest> pending_input_requests = new ConcurrentLinkedQueue<>();
    private final Queue<PlayerDataRequest> pending_player_data_requests = new ConcurrentLinkedQueue<>();

    // Server thread only
    private final List<ChunkRequest> deferred_chunks = new ArrayList<>();

    public ServerRequestManager(Map<UUID, ServerClientConnection> clients, ServerChunkManager chunk_manager) {
        this.clients = clients;
        this.chunk_manager = chunk_manager;
    }

    // ---- Thread-safe enqueue (any thread) ----

    public void queue_chunk_request(UUID client_id, Vector2i position) {
        pending_chunk_requests.add(new ChunkRequest(client_id, position));
    }

    public void queue_input(UUID client_id, PlayerInput input) {
        pending_input_requests.add(new InputRequest(client_id, input));
    }

    public void queue_player_data(UUID client_id, PlayerData data) {
        pending_player_data_requests.add(new PlayerDataRequest(client_id, data));
    }

    // ---- Server thread only ----

    public void process_all() {
        process_inputs();
        process_chunk_requests();
        process_player_data();
    }

    private void process_inputs() {
        InputRequest request;
        while ((request = pending_input_requests.poll()) != null) {
            ServerClientConnection client = clients.get(request.client_id());
            if (client == null) continue; // disconnected

            client.set_last_received_input(request.input());

            PlayerValidator validator = client.get_player().get_validator();
            if (validator != null)
                validator.note_input(request.input());
        }
    }

    private void process_chunk_requests() {
        List<ChunkRequest> work = new ArrayList<>(deferred_chunks);
        deferred_chunks.clear();

        ChunkRequest request;
        while ((request = pending_chunk_requests.poll()) != null)
            work.add(request);

        for (ChunkRequest r : work) {
            ServerClientConnection client_connection = clients.get(r.client_id());
            if (client_connection == null) continue;

            ServerChunk chunk = chunk_manager.request_chunk(r.position());

            if (chunk != null) client_connection.receive_chunk(chunk.encode());

            // not generated yet, retry next tick
            else deferred_chunks.add(r);
        }
    }

    private void process_player_data() {
        PlayerDataRequest request;
        while ((request = pending_player_data_requests.poll()) != null) {
            ServerClientConnection connection = clients.get(request.client_id());
            if (connection == null) continue;

            ServerPlayer player = connection.get_player();

            PlayerValidator.Result result = player.get_validator().validate(request.data());
            // server always stores the verified version
            player.update(result.data());
            if (result.corrected())
                connection.receive_corrected_player_data(result.data());
        }
    }
}