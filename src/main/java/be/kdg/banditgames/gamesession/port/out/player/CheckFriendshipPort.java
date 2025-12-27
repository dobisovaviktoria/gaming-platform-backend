package be.kdg.banditgames.gamesession.port.out.player;

import java.util.UUID;

public interface CheckFriendshipPort {
    boolean areFriends(UUID player1, UUID player2);
}
