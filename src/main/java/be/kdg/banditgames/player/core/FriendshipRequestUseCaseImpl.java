package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.banditgames.player.domain.exceptions.FriendshipNotFoundException;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.port.in.FriendshipRequestUseCase;
import be.kdg.banditgames.player.port.in.commands.*;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SaveFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@Service
public class FriendshipRequestUseCaseImpl implements FriendshipRequestUseCase {

    private final LoadPlayerPort loadPlayerPort;
    private final LoadFriendshipPort loadFriendshipPort;
    private final SaveFriendshipPort saveFriendshipPort;

    public FriendshipRequestUseCaseImpl(LoadPlayerPort loadPlayerPort,  LoadFriendshipPort loadFriendshipPort, SaveFriendshipPort saveFriendshipPort) {
        this.loadPlayerPort = loadPlayerPort;
        this.loadFriendshipPort = loadFriendshipPort;
        this.saveFriendshipPort = saveFriendshipPort;
    }

    @Override
    @Transactional
    public Friendship sendFriendRequest(SendFriendRequestCommand command) {
        if (!loadPlayerPort.existsPlayerWithId(command.requesterId())) {
            throw new PlayerNotFoundException(command.requesterId());
        }

       // recipient
        if (!loadPlayerPort.existsPlayerWithId(command.recipientId())) {
            throw new PlayerNotFoundException(command.recipientId());
        }

        if (command.requesterId().equals(command.recipientId())) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }

        Optional<Friendship> existingFriendship = loadFriendshipPort.findExistingFriendship(
                command.requesterId(),
                command.recipientId()
        );

        if (existingFriendship.isPresent()) {
            FriendshipStatus status = existingFriendship.get().status();

            // Only block if there's an active relationship
            if (status == FriendshipStatus.PENDING ||
                    status == FriendshipStatus.ACCEPTED ||
                    status == FriendshipStatus.BLOCKED) {
                throw new FriendshipAlreadyExistsException(
                        command.requesterId(),
                        command.recipientId()
                );
            }

        }

        // Create new friendship request
        Friendship friendship = Friendship.createPending(
                command.requesterId(),
                command.recipientId()
        );

        return saveFriendshipPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship acceptFriendRequest(AcceptFriendRequestCommand command) {
        Friendship friendship = loadFriendshipPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        if (!friendship.recipientId().equals(command.acceptingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can accept this friendship request");
        }

        friendship.accept();
        return saveFriendshipPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship rejectFriendRequest(RejectFriendRequestCommand command) {
        Friendship friendship = loadFriendshipPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        if (!friendship.recipientId().equals(command.rejectingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can reject this friendship request");
        }

        friendship.reject();
        return saveFriendshipPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship blockPlayer(BlockPlayerCommand command) {
        if (!loadPlayerPort.existsPlayerWithId(command.blockerId())) {
            throw new PlayerNotFoundException(command.blockerId());
        }

        if (!loadPlayerPort.existsPlayerWithId(command.blockedId())) {
            throw new PlayerNotFoundException(command.blockedId());
        }

        if (command.blockerId().equals(command.blockedId())) {
            throw new IllegalArgumentException("Cannot block yourself");
        }

        Optional<Friendship> existingFriendship = loadFriendshipPort.findExistingFriendship(
                command.blockerId(),
                command.blockedId()
        );

        if (existingFriendship.isPresent()) {
            Friendship friendship = existingFriendship.get();
            friendship.block();
            return saveFriendshipPort.saveFriendship(friendship);
        } else {
            Friendship blockedFriendship = Friendship.create(
                    command.blockerId(),
                    command.blockedId(),
                    FriendshipStatus.BLOCKED
            );

            return saveFriendshipPort.saveFriendship(blockedFriendship);
        }
    }
}