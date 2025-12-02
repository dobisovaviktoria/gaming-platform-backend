package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerQueryServiceImplTest {

    @Mock
    private PlayerRepositoryPort playerRepositoryPort;

    @InjectMocks
    private PlayerQueryServiceImpl playerQueryService;

    @Test
    void getCurrentPlayerShouldReturnExistingPlayer() {
        // Arrange
        String authId = "auth-123";
        Player existingPlayer = createTestPlayer();
        GetCurrentUserQuery query = new GetCurrentUserQuery(authId, "test@test.com", "testuser");

        when(playerRepositoryPort.loadByAuthId(authId)).thenReturn(Optional.of(existingPlayer));

        // Act
        Player result = playerQueryService.getCurrentPlayer(query);

        // Assert
        assertThat(result).isEqualTo(existingPlayer);
        verify(playerRepositoryPort, never()).savePlayer(any(), any());
    }

    @Test
    void getCurrentPlayerShouldCreateNewPlayerWhenNotExists() {
        // Arrange
        String authId = "auth-123";
        GetCurrentUserQuery query = new GetCurrentUserQuery(authId, "test@test.com", "testuser");

        when(playerRepositoryPort.loadByAuthId(authId)).thenReturn(Optional.empty());
        when(playerRepositoryPort.savePlayer(any(), eq(authId))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Player result = playerQueryService.getCurrentPlayer(query);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername().value()).isEqualTo("testuser");
        assertThat(result.getEmail().value()).isEqualTo("test@test.com");
        verify(playerRepositoryPort).savePlayer(any(), eq(authId));
    }

    @Test
    void getPlayerFriendsShouldReturnFriendsList() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        PlayerId friendId1 = PlayerId.generate();
        PlayerId friendId2 = PlayerId.generate();

        Player friend1 = new Player(friendId1, new Username("friend1"),
                new Email("f1@test.com"), LocalDateTime.now(), new ArrayList<>());
        Player friend2 = new Player(friendId2, new Username("friend2"),
                new Email("f2@test.com"), LocalDateTime.now(), new ArrayList<>());

        Friendship friendship1 = new Friendship(
                FriendshipId.generate(), playerId, friendId1,
                FriendshipStatus.ACCEPTED, LocalDateTime.now(), LocalDateTime.now()
        );
        Friendship friendship2 = new Friendship(
                FriendshipId.generate(), friendId2, playerId,
                FriendshipStatus.ACCEPTED, LocalDateTime.now(), LocalDateTime.now()
        );

        when(playerRepositoryPort.findAcceptedFriendshipsForPlayer(playerId))
                .thenReturn(Arrays.asList(friendship1, friendship2));
        when(playerRepositoryPort.loadByPlayerId(friendId1)).thenReturn(Optional.of(friend1));
        when(playerRepositoryPort.loadByPlayerId(friendId2)).thenReturn(Optional.of(friend2));

        // Act
        List<Player> result = playerQueryService.getPlayerFriends(new GetPlayerFriendsQuery(playerId));

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).contains(friend1, friend2);
    }

    @Test
    void getPlayerFriendsShouldThrowExceptionWhenFriendNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        PlayerId friendId = PlayerId.generate();

        Friendship friendship = new Friendship(
                FriendshipId.generate(), playerId, friendId,
                FriendshipStatus.ACCEPTED, LocalDateTime.now(), LocalDateTime.now()
        );

        when(playerRepositoryPort.findAcceptedFriendshipsForPlayer(playerId))
                .thenReturn(List.of(friendship));
        when(playerRepositoryPort.loadByPlayerId(friendId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                playerQueryService.getPlayerFriends(new GetPlayerFriendsQuery(playerId))
        ).isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void getAllPlayersWithStatusShouldReturnPlayersWithConnectionStatus() {
        // Arrange
        PlayerId observerId = PlayerId.generate();
        PlayerId player1Id = PlayerId.generate();
        PlayerId player2Id = PlayerId.generate();

        Player observer = createTestPlayer(observerId);
        Player player1 = createTestPlayer(player1Id);
        Player player2 = createTestPlayer(player2Id);

        Friendship friendship = new Friendship(
                FriendshipId.generate(), observerId, player1Id,
                FriendshipStatus.ACCEPTED, LocalDateTime.now(), LocalDateTime.now()
        );

        when(playerRepositoryPort.findAllPlayers())
                .thenReturn(Arrays.asList(observer, player1, player2));
        when(playerRepositoryPort.findFriendshipsInvolvingPlayer(observerId))
                .thenReturn(List.of(friendship));

        // Act
        List<PlayerWithStatus> result = playerQueryService.getAllPlayersWithStatus(observerId);

        // Assert
        assertThat(result).hasSize(2); // observer filtered out
        assertThat(result.stream()
                .filter(p -> p.player().getId().equals(player1Id))
                .findFirst()
                .get()
                .isConnected()
        ).isTrue();
        assertThat(result.stream()
                .filter(p -> p.player().getId().equals(player2Id))
                .findFirst()
                .get()
                .isConnected()
        ).isFalse();
    }

    @Test
    void getPlayerProfileShouldReturnPlayer() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        Player player = createTestPlayer(playerId);

        when(playerRepositoryPort.loadByPlayerId(playerId)).thenReturn(Optional.of(player));

        // Act
        Player result = playerQueryService.getPlayerProfile(playerId);

        // Assert
        assertThat(result).isEqualTo(player);
    }

    @Test
    void getPlayerProfileShouldThrowExceptionWhenNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.generate();

        when(playerRepositoryPort.loadByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> playerQueryService.getPlayerProfile(playerId))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void getPendingFriendRequestsShouldReturnPendingRequests() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        Friendship pendingRequest = new Friendship(
                FriendshipId.generate(),
                PlayerId.generate(),
                playerId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        when(playerRepositoryPort.findPendingFriendRequestsForPlayer(playerId))
                .thenReturn(List.of(pendingRequest));

        // Act
        List<Friendship> result = playerQueryService.getPendingFriendRequests(playerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(FriendshipStatus.PENDING);
    }

    private Player createTestPlayer() {
        return createTestPlayer(PlayerId.generate());
    }

    private Player createTestPlayer(PlayerId playerId) {
        return new Player(
                playerId,
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>()
        );
    }
}