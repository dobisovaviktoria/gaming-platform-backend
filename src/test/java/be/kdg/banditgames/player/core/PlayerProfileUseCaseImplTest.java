package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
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
class PlayerProfileUseCaseImplTest {

    @Mock
    private LoadPlayerPort loadPlayerPort;

    @InjectMocks
    private PlayerProfileUseCaseImpl playerQueryService;

    @Test
    void currentPlayerShouldReturnExistingPlayer() {
        // Arrange
        String authId = "auth-123";
        Player existingPlayer = createTestPlayer();
        GetCurrentUserQuery query = new GetCurrentUserQuery(authId, "test@test.com", "testuser");

        when(loadPlayerPort.findByAuthId(authId)).thenReturn(Optional.of(existingPlayer));

        // Act
        Player result = playerQueryService.currentPlayer(query);

        // Assert
        assertThat(result).isEqualTo(existingPlayer);
        verify(loadPlayerPort, never()).savePlayer(any(), any());
    }

    @Test
    void currentPlayerShouldCreatePlayerWhenNotExists() {
        // Arrange
        String authId = "auth-123";
        GetCurrentUserQuery query = new GetCurrentUserQuery(authId, "test@test.com", "testuser");

        when(loadPlayerPort.findByAuthId(authId)).thenReturn(Optional.empty());
        when(loadPlayerPort.savePlayer(any(), eq(authId))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Player result = playerQueryService.currentPlayer(query);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.username().value()).isEqualTo("testuser");
        assertThat(result.email().value()).isEqualTo("test@test.com");
        verify(loadPlayerPort).savePlayer(any(), eq(authId));
    }

    @Test
    void playerFriendsShouldReturnFriendsList() {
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

        when(loadPlayerPort.loadAcceptedFriendshipsForPlayer(playerId))
                .thenReturn(Arrays.asList(friendship1, friendship2));
        when(loadPlayerPort.findByPlayerId(friendId1)).thenReturn(Optional.of(friend1));
        when(loadPlayerPort.findByPlayerId(friendId2)).thenReturn(Optional.of(friend2));

        // Act
        List<Player> result = playerQueryService.playerFriends(new GetPlayerFriendsQuery(playerId));

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).contains(friend1, friend2);
    }

    @Test
    void playerFriendsShouldThrowExceptionWhenFriendNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        PlayerId friendId = PlayerId.generate();

        Friendship friendship = new Friendship(
                FriendshipId.generate(), playerId, friendId,
                FriendshipStatus.ACCEPTED, LocalDateTime.now(), LocalDateTime.now()
        );

        when(loadPlayerPort.loadAcceptedFriendshipsForPlayer(playerId))
                .thenReturn(List.of(friendship));
        when(loadPlayerPort.findByPlayerId(friendId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                playerQueryService.playerFriends(new GetPlayerFriendsQuery(playerId))
        ).isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void allPlayersWithStatusShouldReturnPlayersWithConnectionStatus() {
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

        when(loadPlayerPort.findAllPlayers())
                .thenReturn(Arrays.asList(observer, player1, player2));
        when(loadPlayerPort.loadFriendshipsInvolvingPlayer(observerId))
                .thenReturn(List.of(friendship));

        // Act
        List<PlayerWithStatus> result = playerQueryService.allPlayersWithStatus(observerId);

        // Assert
        assertThat(result).hasSize(2); // observer filtered out
        assertThat(result.stream()
                .filter(p -> p.player().id().equals(player1Id))
                .findFirst()
                .get()
                .isConnected()
        ).isTrue();
        assertThat(result.stream()
                .filter(p -> p.player().id().equals(player2Id))
                .findFirst()
                .get()
                .isConnected()
        ).isFalse();
    }

    @Test
    void player() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        Player player = createTestPlayer(playerId);

        when(loadPlayerPort.findByPlayerId(playerId)).thenReturn(Optional.of(player));

        // Act
        Player result = playerQueryService.playerProfile(playerId);

        // Assert
        assertThat(result).isEqualTo(player);
    }

    @Test
    void playerProfileShouldThrowExceptionWhenNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.generate();

        when(loadPlayerPort.findByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> playerQueryService.playerProfile(playerId))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void pendingRequests() {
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

        when(loadPlayerPort.loadPendingFriendRequestsForPlayer(playerId))
                .thenReturn(List.of(pendingRequest));

        // Act
        List<Friendship> result = playerQueryService.pendingFriendRequests(playerId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(FriendshipStatus.PENDING);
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