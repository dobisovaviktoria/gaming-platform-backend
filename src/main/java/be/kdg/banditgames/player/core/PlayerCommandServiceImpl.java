package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.banditgames.player.domain.exceptions.FriendshipNotFoundException;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.port.in.PlayerCommandService;
import be.kdg.banditgames.player.port.in.commands.AcceptFriendRequestCommand;
import be.kdg.banditgames.player.port.in.commands.BlockPlayerCommand;
import be.kdg.banditgames.player.port.in.commands.RejectFriendRequestCommand;
import be.kdg.banditgames.player.port.in.commands.SendFriendRequestCommand;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PlayerCommandServiceImpl implements PlayerCommandService {

    private final PlayerRepositoryPort playerRepositoryPort;

    public PlayerCommandServiceImpl(PlayerRepositoryPort playerRepositoryPort) {
        this.playerRepositoryPort = playerRepositoryPort;
    }

    @Override
    @Transactional
    public Friendship sendFriendRequest(SendFriendRequestCommand command) {
        // Validate players exist [requester]
        if (!playerRepositoryPort.existsPlayerWithId(command.requesterId())) {
            throw new PlayerNotFoundException(command.requesterId());
        }
       // recipient
        if (!playerRepositoryPort.existsPlayerWithId(command.recipientId())) {
            throw new PlayerNotFoundException(command.recipientId());
        }

        // Prevent self-friending
        if (command.requesterId().equals(command.recipientId())) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }

        // Check for existing friendships between these players
        Optional<Friendship> existingFriendship = playerRepositoryPort.findExistingFriendship(
                command.requesterId(),
                command.recipientId()
        );

        if (existingFriendship.isPresent()) {
            FriendshipStatus status = existingFriendship.get().getStatus();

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
        Friendship friendship = Friendship.createRequest(
                command.requesterId(),
                command.recipientId()
        );

        return playerRepositoryPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship acceptFriendRequest(AcceptFriendRequestCommand command) {
        // Load the friendship
        Friendship friendship = playerRepositoryPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        // Verify the accepting player is the recipient
        if (!friendship.getRecipientId().equals(command.acceptingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can accept this friendship request");
        }

        // Accept the friendship
        friendship.accept();
        return playerRepositoryPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship rejectFriendRequest(RejectFriendRequestCommand command) {
        // Load the friendship
        Friendship friendship = playerRepositoryPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        // Verify the rejecting player is the recipient
        if (!friendship.getRecipientId().equals(command.rejectingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can reject this friendship request");
        }

        // Reject the friendship
        friendship.reject();
        return playerRepositoryPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship blockPlayer(BlockPlayerCommand command) {
        // Validate players exist
        if (!playerRepositoryPort.existsPlayerWithId(command.blockerId())) {
            throw new PlayerNotFoundException(command.blockerId());
        }

        if (!playerRepositoryPort.existsPlayerWithId(command.blockedId())) {
            throw new PlayerNotFoundException(command.blockedId());
        }

        // Prevent self-blocking
        if (command.blockerId().equals(command.blockedId())) {
            throw new IllegalArgumentException("Cannot block yourself");
        }

        // Check if friendship already exists
        Optional<Friendship> existingFriendship = playerRepositoryPort.findExistingFriendship(
                command.blockerId(),
                command.blockedId()
        );

        if (existingFriendship.isPresent()) {
            // Block the existing friendship
            Friendship friendship = existingFriendship.get();
            friendship.block();
            return playerRepositoryPort.saveFriendship(friendship);
        } else {
            // Create a new blocked relationship
            Friendship blockedFriendship = new Friendship(
                    FriendshipId.generate(),
                    command.blockerId(),
                    command.blockedId(),
                    FriendshipStatus.BLOCKED,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            return playerRepositoryPort.saveFriendship(blockedFriendship);
        }
    }
}