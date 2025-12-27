package be.kdg.banditgames.player.port.in;

import java.util.UUID;

public interface FriendshipQueryUseCase {
    boolean areFriends(UUID player1Id, UUID player2Id);
}