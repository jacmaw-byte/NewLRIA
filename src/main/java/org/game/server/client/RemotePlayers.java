package org.game.server.client;

import org.game.player.common.MultiplayerPlayer;
import org.game.player.common.MultiplayerPlayerClientSide;

import java.util.*;

class RemotePlayers {
    private final Map<UUID, MultiplayerPlayerClientSide> players = new HashMap<>();

    /** Applies a server snapshot. Does nothing if received is null. */
    void apply(ArrayList<MultiplayerPlayer> received) {
        if (received == null) return;

        Set<UUID> active = new HashSet<>();

        for (MultiplayerPlayer incoming : received) {
            UUID uuid = incoming.uuid();
            active.add(uuid);

            MultiplayerPlayerClientSide existing = players.get(uuid);
            if (existing != null) {
                existing.last_position.set(existing.player.position());
                existing.player = incoming;
                existing.time_since_update = 0;
            } else {
                players.put(uuid, new MultiplayerPlayerClientSide(incoming));
            }
        }

        players.keySet().retainAll(active);
    }

    List<MultiplayerPlayerClientSide> get_all() {
        return List.copyOf(players.values());
    }

    void clear() {
        players.clear();
    }
}