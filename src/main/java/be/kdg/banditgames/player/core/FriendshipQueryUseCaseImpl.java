package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.FriendshipQueryUseCase;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class FriendshipQueryUseCaseImpl implements FriendshipQueryUseCase {

    private final LoadFriendshipPort loadFriendshipPort;

    public FriendshipQueryUseCaseImpl(LoadFriendshipPort loadFriendshipPort) {
        this.loadFriendshipPort = loadFriendshipPort;
    }

    @Override
    public boolean areFriends(UUID player1Id, UUID player2Id) {
        Optional<Friendship> friendship = loadFriendshipPort.findExistingFriendship(
                new PlayerId(player1Id), 
                new PlayerId(player2Id)
        );
        return friendship.isPresent() && friendship.get().status() == FriendshipStatus.ACCEPTED;
    }
}