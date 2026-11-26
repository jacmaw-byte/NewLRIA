package org.game.server.server;

import org.game.chunkManager.server.ServerChunkManager;
import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.PlayerData;
import org.game.server.server.clientConnection.ServerClientConnection;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

public class PlayerSynchroniser {
    private final Map<UUID, ServerClientConnection> clients;
    private final ServerChunkManager chunk_manager;

    public PlayerSynchroniser(Map<UUID, ServerClientConnection> clients, ServerChunkManager chunk_manager) {
        this.clients = clients;
        this.chunk_manager = chunk_manager;
    }

    /** Server thread only. Call once per tick. */
    public void sync() {
        ArrayList<MultiplayerPlayer> players = collect_players();
        broadcast_other_players(players);
    }

    private ArrayList<MultiplayerPlayer> collect_players() {
        ArrayList<MultiplayerPlayer> players = new ArrayList<>();

        for (ServerClientConnection client : clients.values()) {
            client.update_tick();

            PlayerData data = client.get_player().get_data();
            if (data == null) continue;

            Vector2f position = new Vector2f(data.x(), data.y());

            chunk_manager.generate_chunks_around_player(position);

            players.add(new MultiplayerPlayer(
                    "player",
                    client.get_player().get_uuid(),
                    position,
                    data.flipped()
            ));
        }

        return players;
    }

    private void broadcast_other_players(ArrayList<MultiplayerPlayer> players) {
        for (ServerClientConnection client : clients.values()) {
            UUID own_id = client.get_player().get_uuid();

            // Don't send the client their own player
            ArrayList<MultiplayerPlayer> others = new ArrayList<>();
            for (MultiplayerPlayer player : players) {
                if (!player.uuid().equals(own_id))
                    others.add(player);
            }

            client.receive_other_players(others);
        }
    }
}