package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.banditgames.player.domain.exceptions.FriendshipNotFoundException;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.port.in.PlayerCommandService;
import be.kdg.banditgames.player.port.in.commands.*;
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
        if (!playerRepositoryPort.existsPlayerWithId(command.requesterId())) {
            throw new PlayerNotFoundException(command.requesterId());
        }

       // recipient
        if (!playerRepositoryPort.existsPlayerWithId(command.recipientId())) {
            throw new PlayerNotFoundException(command.recipientId());
        }

        if (command.requesterId().equals(command.recipientId())) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }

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
        Friendship friendship = playerRepositoryPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        if (!friendship.getRecipientId().equals(command.acceptingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can accept this friendship request");
        }

        friendship.accept();
        return playerRepositoryPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship rejectFriendRequest(RejectFriendRequestCommand command) {
        Friendship friendship = playerRepositoryPort.findFriendshipById(command.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException(command.friendshipId()));

        if (!friendship.getRecipientId().equals(command.rejectingPlayerId())) {
            throw new IllegalArgumentException("Only the recipient can reject this friendship request");
        }

        friendship.reject();
        return playerRepositoryPort.saveFriendship(friendship);
    }

    @Override
    @Transactional
    public Friendship blockPlayer(BlockPlayerCommand command) {
        if (!playerRepositoryPort.existsPlayerWithId(command.blockerId())) {
            throw new PlayerNotFoundException(command.blockerId());
        }

        if (!playerRepositoryPort.existsPlayerWithId(command.blockedId())) {
            throw new PlayerNotFoundException(command.blockedId());
        }

        if (command.blockerId().equals(command.blockedId())) {
            throw new IllegalArgumentException("Cannot block yourself");
        }

        Optional<Friendship> existingFriendship = playerRepositoryPort.findExistingFriendship(
                command.blockerId(),
                command.blockedId()
        );

        if (existingFriendship.isPresent()) {
            Friendship friendship = existingFriendship.get();
            friendship.block();
            return playerRepositoryPort.saveFriendship(friendship);
        } else {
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

    @Override
    public void addFavoriteGame(AddFavoriteGameCommand command) {
        Player player = playerRepositoryPort.loadByPlayerId(command.playerId())
                .orElseThrow(() -> new PlayerNotFoundException(command.playerId()));

        player.addFavoriteGame(command.gameId());
        playerRepositoryPort.updatePlayer(player);
    }

    @Override
    public void removeFavoriteGame(RemoveFavoriteGameCommand command) {
        Player player = playerRepositoryPort.loadByPlayerId(command.playerId())
                .orElseThrow(() -> new PlayerNotFoundException(command.playerId()));

        player.removeFavoriteGame(command.gameId());

        playerRepositoryPort.updatePlayer(player);
    }
}