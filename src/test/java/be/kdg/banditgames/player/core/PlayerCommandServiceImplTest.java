package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.banditgames.player.domain.exceptions.FriendshipNotFoundException;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.port.in.commands.*;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerCommandServiceImplTest {

    @Mock
    private PlayerRepositoryPort playerRepositoryPort;

    @InjectMocks
    private PlayerCommandServiceImpl playerCommandService;

    @Test
    void sendFriendRequestShouldCreateFriendshipWhenValid() {
        // Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(playerRepositoryPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(playerRepositoryPort.existsPlayerWithId(recipientId)).thenReturn(true);
        when(playerRepositoryPort.findExistingFriendship(requesterId, recipientId))
                .thenReturn(Optional.empty());
        when(playerRepositoryPort.saveFriendship(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Friendship result = playerCommandService.sendFriendRequest(command);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(FriendshipStatus.PENDING);
        verify(playerRepositoryPort).saveFriendship(any());
    }

    @Test
    void sendFriendRequestShouldThrowExceptionWhenRequesterNotFound() {
        // Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(playerRepositoryPort.existsPlayerWithId(requesterId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.sendFriendRequest(command))
                .isInstanceOf(PlayerNotFoundException.class);
        verify(playerRepositoryPort, never()).saveFriendship(any());
    }

    @Test
    void sendFriendRequestShouldThrowExceptionWhenRecipientNotFound() {
        // Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(playerRepositoryPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(playerRepositoryPort.existsPlayerWithId(recipientId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.sendFriendRequest(command))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void sendFriendRequestShouldThrowExceptionWhenSendingToSelf() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(playerId, playerId);

        when(playerRepositoryPort.existsPlayerWithId(playerId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.sendFriendRequest(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot send friend request to yourself");
    }

    @Test
    void sendFriendRequestShouldThrowExceptionWhenFriendshipAlreadyExists() {
        // Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        Friendship existingFriendship = new Friendship(
                FriendshipId.generate(),
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        when(playerRepositoryPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(playerRepositoryPort.existsPlayerWithId(recipientId)).thenReturn(true);
        when(playerRepositoryPort.findExistingFriendship(requesterId, recipientId))
                .thenReturn(Optional.of(existingFriendship));

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.sendFriendRequest(command))
                .isInstanceOf(FriendshipAlreadyExistsException.class);
    }

    @Test
    void acceptFriendRequestShouldAcceptFriendshipWhenValid() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.generate();
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, recipientId);

        Friendship friendship = new Friendship(
                friendshipId,
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        when(playerRepositoryPort.findFriendshipById(friendshipId))
                .thenReturn(Optional.of(friendship));
        when(playerRepositoryPort.saveFriendship(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Friendship result = playerCommandService.acceptFriendRequest(command);

        // Assert
        assertThat(result.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        verify(playerRepositoryPort).saveFriendship(any());
    }

    @Test
    void acceptFriendRequestShouldThrowExceptionWhenFriendshipNotFound() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.generate();
        PlayerId recipientId = PlayerId.generate();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, recipientId);

        when(playerRepositoryPort.findFriendshipById(friendshipId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.acceptFriendRequest(command))
                .isInstanceOf(FriendshipNotFoundException.class);
    }

    @Test
    void acceptFriendRequestShouldThrowExceptionWhenNotRecipient() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.generate();
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        PlayerId wrongPlayerId = PlayerId.generate();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, wrongPlayerId);

        Friendship friendship = new Friendship(
                friendshipId,
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        when(playerRepositoryPort.findFriendshipById(friendshipId))
                .thenReturn(Optional.of(friendship));

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.acceptFriendRequest(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only the recipient can accept");
    }

    @Test
    void rejectFriendRequestShouldRejectFriendshipWhenValid() {
        // Arrange
        FriendshipId friendshipId = FriendshipId.generate();
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        RejectFriendRequestCommand command = new RejectFriendRequestCommand(friendshipId, recipientId);

        Friendship friendship = new Friendship(
                friendshipId,
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        when(playerRepositoryPort.findFriendshipById(friendshipId))
                .thenReturn(Optional.of(friendship));
        when(playerRepositoryPort.saveFriendship(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Friendship result = playerCommandService.rejectFriendRequest(command);

        // Assert
        assertThat(result.getStatus()).isEqualTo(FriendshipStatus.REJECTED);
        verify(playerRepositoryPort).saveFriendship(any());
    }

    @Test
    void blockPlayerShouldBlockPlayerWhenNoExistingFriendship() {
        // Arrange
        PlayerId blockerId = PlayerId.generate();
        PlayerId blockedId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(blockerId, blockedId);

        when(playerRepositoryPort.existsPlayerWithId(blockerId)).thenReturn(true);
        when(playerRepositoryPort.existsPlayerWithId(blockedId)).thenReturn(true);
        when(playerRepositoryPort.findExistingFriendship(blockerId, blockedId))
                .thenReturn(Optional.empty());
        when(playerRepositoryPort.saveFriendship(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Friendship result = playerCommandService.blockPlayer(command);

        // Assert
        assertThat(result.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
        verify(playerRepositoryPort).saveFriendship(any());
    }

    @Test
    void blockPlayerShouldUpdateExistingFriendshipWhenFriendshipExists() {
        // Arrange
        PlayerId blockerId = PlayerId.generate();
        PlayerId blockedId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(blockerId, blockedId);

        Friendship existingFriendship = new Friendship(
                FriendshipId.generate(),
                blockerId,
                blockedId,
                FriendshipStatus.ACCEPTED,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(playerRepositoryPort.existsPlayerWithId(blockerId)).thenReturn(true);
        when(playerRepositoryPort.existsPlayerWithId(blockedId)).thenReturn(true);
        when(playerRepositoryPort.findExistingFriendship(blockerId, blockedId))
                .thenReturn(Optional.of(existingFriendship));
        when(playerRepositoryPort.saveFriendship(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Friendship result = playerCommandService.blockPlayer(command);

        // Assert
        assertThat(result.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
        verify(playerRepositoryPort).saveFriendship(any());
    }

    @Test
    void blockPlayerShouldThrowExceptionWhenBlockingSelf() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(playerId, playerId);

        when(playerRepositoryPort.existsPlayerWithId(playerId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.blockPlayer(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot block yourself");
    }

    @Test
    void addFavoriteGameShouldAddGame() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = GameId.generate();
        AddFavoriteGameCommand command = new AddFavoriteGameCommand(playerId, gameId);

        Player player = new Player(
                playerId,
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>()
        );

        when(playerRepositoryPort.loadByPlayerId(playerId)).thenReturn(Optional.of(player));

        // Act
        playerCommandService.addFavoriteGame(command);

        // Assert
        verify(playerRepositoryPort).updatePlayer(argThat(p ->
                p.getFavoriteGames().contains(gameId)
        ));
    }

    @Test
    void addFavoriteGameShouldThrowExceptionWhenPlayerNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = GameId.generate();
        AddFavoriteGameCommand command = new AddFavoriteGameCommand(playerId, gameId);

        when(playerRepositoryPort.loadByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> playerCommandService.addFavoriteGame(command))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void removeFavoriteGameShouldRemoveGame() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = GameId.generate();
        RemoveFavoriteGameCommand command = new RemoveFavoriteGameCommand(playerId, gameId);

        Player player = new Player(
                playerId,
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>(List.of(gameId))
        );

        when(playerRepositoryPort.loadByPlayerId(playerId)).thenReturn(Optional.of(player));

        // Act
        playerCommandService.removeFavoriteGame(command);

        // Assert
        verify(playerRepositoryPort).updatePlayer(argThat(p ->
                !p.getFavoriteGames().contains(gameId)
        ));
    }
}