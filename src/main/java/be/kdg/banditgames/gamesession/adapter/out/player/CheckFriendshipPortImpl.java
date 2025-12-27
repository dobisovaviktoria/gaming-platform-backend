package be.kdg.banditgames.gamesession.adapter.out.player;

import be.kdg.banditgames.gamesession.port.out.player.CheckFriendshipPort;
import be.kdg.banditgames.player.port.in.FriendshipQueryUseCase;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CheckFriendshipPortImpl implements CheckFriendshipPort {

    private final FriendshipQueryUseCase friendshipQueryUseCase;

    public CheckFriendshipPortImpl(FriendshipQueryUseCase friendshipQueryUseCase) {
        this.friendshipQueryUseCase = friendshipQueryUseCase;
    }

    @Override
    public boolean areFriends(UUID player1, UUID player2) {
        return friendshipQueryUseCase.areFriends(player1, player2);
    }
}