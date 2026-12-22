package org.game.server.server.clientConnection;

import org.game.chunkManager.server.ChunkData;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.PlayerData;
import org.game.player.common.PlayerInput;
import org.game.player.server.ServerPlayer;
import org.game.server.client.Client;
import org.game.server.server.HostServer;

import java.util.ArrayList;
import java.util.UUID;

// The server's interface with the clients
public class HostClientConnection implements ServerClientConnection {
    private volatile PlayerInput last_received_input;
    private ServerPlayer player;
    private Client client;
    private HostServer server;

    public HostClientConnection(HostServer server, Client client){
        this.server = server;
        this.client = client;

        player = new ServerPlayer(UUID.randomUUID());
        last_received_input = new PlayerInput(false, false, false, false, false, false);
    }

    @Override
    public void connect(UUID id){
        client.connect(id);
    }

    @Override
    public void disconnect() {
        client.enqueue_destroy();
    }

    @Override
    public void receive_chunk(ChunkData chunk) { client.receive_chunk(chunk); }

    @Override
    public void receive_chunk_update(ChunkData chunk) {
        client.receive_chunk_update(chunk);
    }

    @Override
    public void receive_corrected_player_data(PlayerData data) {
        client.receive_player_data(data);
    }

    @Override
    public void update_tick() {
        client.server_tick();
    }

    @Override
    public void receive_other_players(ArrayList<MultiplayerPlayer> players) {
        client.receive_players(players);
    }

    @Override
    public PlayerInput get_last_received_input() { return last_received_input; }
    @Override
    public void set_last_received_input(PlayerInput input) { last_received_input = input; }

    @Override
    public ServerPlayer get_player() { return player; }
}
