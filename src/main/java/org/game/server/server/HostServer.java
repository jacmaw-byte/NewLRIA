package org.game.server.server;

import org.game.chunkManager.server.ChunkData;
import org.game.chunkManager.server.ServerChunk;
import org.game.chunkManager.server.ServerChunkManager;
import org.game.chunkManager.server.structureManager.StructureManager;
import org.game.player.common.PlayerData;
import org.game.player.common.PlayerInput;
import org.game.player.common.PlayerValidator;
import org.game.player.server.ServerTerrainView;
import org.game.server.client.Client;
import org.game.server.server.clientConnection.HostClientConnection;
import org.game.server.server.clientConnection.RemoteClientConnection;
import org.game.server.server.clientConnection.RemoteConnectionsHandler;
import org.game.server.server.clientConnection.ServerClientConnection;
import org.game.terrain.NoiseManager;
import org.joml.Vector2i;

import java.io.IOException;
import java.util.HashMap;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.Constants.TICK_TIME;

public class HostServer implements Server, Runnable {
    private final ConcurrentHashMap<UUID, ServerClientConnection> clients = new ConcurrentHashMap<>();
    private final Queue<ServerClientConnection> pending_clients = new ConcurrentLinkedQueue<>();
    private final Queue<UUID> pending_disconnects = new ConcurrentLinkedQueue<>();

    private ServerChunkManager chunk_manager;
    private ServerRequestManager request_manager;
    private PlayerSynchroniser player_synchroniser;
    private StructureManager structure_manager;

    private NoiseManager noise_manager;
    private RemoteConnectionsHandler remote_connections_handler;

    private volatile boolean running;
    private Thread server_thread;

    public HostServer(String seed) {
        noise_manager = new NoiseManager(seed);
        try {
            remote_connections_handler = new RemoteConnectionsHandler(25565, this);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        chunk_manager = new ServerChunkManager(this);
        request_manager = new ServerRequestManager(clients, chunk_manager);
        player_synchroniser = new PlayerSynchroniser(clients, chunk_manager);
        structure_manager = new StructureManager(chunk_manager);
    }

    public void start() {
        running = true;
        remote_connections_handler.start();

        server_thread = new Thread(this, "HostServer");
        server_thread.start();
    }

    // ---- Client connection ----

    public void disconnect_client(UUID id) {
        pending_disconnects.add(id);
    }

    public void connect_remote_client(RemoteClientConnection client_connection) {
        pending_clients.add(client_connection);
    }

    public void create_host_client(Client client) {
        pending_clients.add(new HostClientConnection(this, client));
    }

    private void poll_pending_clients() {
        ServerClientConnection client;

        while ((client = pending_clients.poll()) != null) {
            client.connect(client.get_player().get_uuid());
            client.get_player().set_validator(new PlayerValidator(new ServerTerrainView(chunk_manager)));
            clients.put(client.get_player().get_uuid(), client);
        }

        UUID disconnect_uuid;

        while ((disconnect_uuid = pending_disconnects.poll()) != null) {
            clients.remove(disconnect_uuid);
        }
    }

    private void poll_dirty_chunks() {
        ServerChunk chunk;

        while ((chunk = chunk_manager.poll_dirty_chunk()) != null) {
            ChunkData encoded_chunk = chunk.encode();

            for (ServerClientConnection client : clients.values()) {
                client.receive_chunk_update(encoded_chunk);
            }
        }
    }

    // ---- Server interface: just hand off to the request manager ----

    @Override
    public void receive_inputs(UUID client_id, PlayerInput input) {
        request_manager.queue_input(client_id, input);
    }

    @Override
    public void receive_player_data(UUID client_id, PlayerData data) {
        request_manager.queue_player_data(client_id, data);
    }

    @Override
    public void request_chunk(UUID client_id, Vector2i position) {
        request_manager.queue_chunk_request(client_id, position);
    }

    // ---- Loop ----

    @Override
    public void run() {
        long last_time = System.nanoTime();
        double accumulator = 0;

        while (running) {
            long current_time = System.nanoTime();
            double frame_time = (current_time - last_time) / 1_000_000_000.0;
            last_time = current_time;

            // The min reduces stutters
            accumulator += Math.min(frame_time, 0.25);

            while (accumulator >= TICK_TIME) {
                tick(TICK_TIME);
                accumulator -= TICK_TIME;
            }

            try {
                Thread.sleep(1); // Thread.yield() would still spin a core
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void tick(double delta_time) {
        poll_pending_clients();
        poll_dirty_chunks();
        structure_manager.tick();
        request_manager.process_all();
        player_synchroniser.sync();
    }

    @Override
    public synchronized void stop() {
        if (!running) return;

        // 1. Stop accepting new connections
        remote_connections_handler.stop();

        // 2. Stop the server loop
        running = false;

        // 3. Wait for the server thread to finish
        if (server_thread != null && server_thread != Thread.currentThread()) {
            try {
                server_thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 4. Disconnect all connected clients
        for (ServerClientConnection connection : clients.values()) {
            connection.disconnect();
        }

        // 5. Disconnect clients that were waiting to be processed
        ServerClientConnection pending;
        while ((pending = pending_clients.poll()) != null) {
            pending.disconnect();
        }

        // 6. Clear references
        clients.clear();
    }

    public PlayerData get_player_data(UUID client_id) {
        return clients.get(client_id).get_player().get_data();
    }

    public NoiseManager get_noise_manager() { return noise_manager; }
    public ServerChunkManager get_chunk_manager() { return chunk_manager; }
    public StructureManager get_structure_manager() { return structure_manager; }
}