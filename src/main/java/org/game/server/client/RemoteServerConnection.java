package org.game.server.client;

import org.game.chunkManager.server.ChunkData;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.PlayerData;
import org.game.player.common.PlayerInput;
import org.game.server.requests.ChunkRequest;
import org.game.server.requests.PlayerDataRequest;
import org.game.server.requests.networkMessages.*;
import org.game.server.server.Server;
import org.game.server.server.clientConnection.RemoteClientConnection;
import org.joml.Vector2i;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.UUID;

public class RemoteServerConnection implements Server {
    private int port;
    private String ip;

    private Client client;

    Socket socket;
    ObjectOutputStream output;
    ObjectInputStream input;

    public void connect(String ip, int port, Client client) throws IOException {
        this.ip = ip;
        this.port = port;
        this.client = client;

        socket = new Socket(ip, port);

        output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();

        input = new ObjectInputStream(socket.getInputStream());

        start();
    }

    public void start() {
        Thread receiver = new Thread(
                this::receiveMessages,
                "Server-Receiver"
        );

        receiver.start();
    }

    private void receiveMessages() {

        try {
            while (!socket.isClosed()) {

                Object message = input.readObject();

                handleMessage(message);
            }

        } catch (IOException | ClassNotFoundException e) {
            stop();
        }
    }

    // Process messages received from the server
    private void handleMessage(Object message) {

        if (message instanceof TickMessage) {
            client.server_tick();
        }

        else if (message instanceof OtherPlayersMessage(ArrayList<MultiplayerPlayer> players)) {
            client.receive_players(players);
        }

        else if (message instanceof ChunkMessage(ChunkData chunkData)) {
            client.receive_chunk(chunkData);
        }

        else if (message instanceof ChunkUpdateMessage(ChunkData chunkData)) {
            client.receive_chunk_update(chunkData);
        }

        else if (message instanceof ConnectMessage(UUID id)) {
            client.connect(id);
        }

        else if (message instanceof PlayerDataCorrectionMessage(PlayerData data)) {
            client.receive_player_data(data);
        }

        else if (message instanceof DisconnectMessage) {
            client.enqueue_disconnect();
        }
    }

    public synchronized void send(Object message) {
        try {
            output.writeObject(message);
            output.flush();
            output.reset();

        } catch (IOException e) {
            stop();
        }
    }

    @Override
    public void receive_inputs(UUID client_id, PlayerInput input) {
        send(new PlayerInputMessage(client_id, input));
    }

    @Override
    public void request_chunk(UUID client_id, Vector2i position) {
        send(new ChunkRequestMessage(new ChunkRequest(client_id, position)));
    }

    @Override
    public void receive_player_data(UUID client_id, PlayerData data) {
        send(new PlayerDataRequestMessage(new PlayerDataRequest(client_id, data)));
    }

    @Override
    public void stop() {
        try {
            client.enqueue_destroy();

            socket.close();
            output.close();
            input.close();
        } catch (IOException ignored) {
        }
    }
}
