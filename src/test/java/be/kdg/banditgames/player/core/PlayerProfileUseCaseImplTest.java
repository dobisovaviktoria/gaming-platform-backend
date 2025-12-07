package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.*;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.port.in.commands.GetCurrentUserCommand;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlayerProfileUseCaseImplTest {

    private LoadPlayerPort loadPlayerPort;
    private LoadFriendshipPort loadFriendshipPort;
    private SavePlayerPort savePlayerPort;

    private PlayerProfileUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadPlayerPort = Mockito.mock(LoadPlayerPort.class);
        loadFriendshipPort = Mockito.mock(LoadFriendshipPort.class);
        savePlayerPort = Mockito.mock(SavePlayerPort.class);

        useCase = new PlayerProfileUseCaseImpl(loadPlayerPort, loadFriendshipPort, savePlayerPort);
    }

    @Test
    void shouldReturnExistingPlayerWhenPlayerAlreadyExists() {
        // Arrange
        String authId = "auth123";
        GetCurrentUserCommand command = new GetCurrentUserCommand(authId, "TestUser", "test@example.com");

        Player existing = Player.create(new Username("TestUser"), new Email("test@example.com"));
        when(loadPlayerPort.findByAuthId(authId)).thenReturn(Optional.of(existing));

        // Act
        Player result = useCase.currentPlayer(command);

        // Assert
        assertThat(result).isEqualTo(existing);
        verify(savePlayerPort, never()).savePlayer(any(), any());
    }

    @Test
    void shouldCreateAndReturnNewPlayerWhenPlayerDoesNotExist() {
        // Arrange
        String authId = "auth123";
        GetCurrentUserCommand command = new GetCurrentUserCommand(authId, "new@example.com", "NewUser");

        when(loadPlayerPort.findByAuthId(authId)).thenReturn(Optional.empty());

        Player created = Player.create(new Username("NewUser"), new Email("new@example.com"));
        when(savePlayerPort.savePlayer(any(Player.class), eq(authId))).thenReturn(created);

        // Act
        Player result = useCase.currentPlayer(command);

        // Assert
        assertThat(result.username().value()).isEqualTo("NewUser");
        verify(savePlayerPort).savePlayer(any(Player.class), eq(authId));
    }

    @Test
    void shouldReturnFriendsOfPlayer() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        PlayerId friend1 = new PlayerId(UUID.randomUUID());
        PlayerId friend2 = new PlayerId(UUID.randomUUID());

        Friendship f1 = Friendship.create(me, friend1, FriendshipStatus.ACCEPTED);
        Friendship f2 = Friendship.create(friend2, me, FriendshipStatus.ACCEPTED);

        Player p1 = Player.create(new Username("Allan"), new Email("a@example.com"));
        Player p2 = Player.create(new Username("Berta"), new Email("b@example.com"));

        when(loadFriendshipPort.findAcceptedFriendshipsForPlayer(me))
                .thenReturn(List.of(f1, f2));

        when(loadPlayerPort.findByPlayerId(friend1)).thenReturn(Optional.of(p1));
        when(loadPlayerPort.findByPlayerId(friend2)).thenReturn(Optional.of(p2));

        // Act
        List<Player> result = useCase.playerFriends(me);

        // Assert
        assertThat(result).containsExactlyInAnyOrder(p1, p2);
    }

    @Test
    void shouldThrowWhenAFriendDoesNotExistInDatabase() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        PlayerId missingFriend = new PlayerId(UUID.randomUUID());

        Friendship f1 = Friendship.create(me, missingFriend, FriendshipStatus.ACCEPTED);

        when(loadFriendshipPort.findAcceptedFriendshipsForPlayer(me))
                .thenReturn(List.of(f1));

        when(loadPlayerPort.findByPlayerId(missingFriend)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> useCase.playerFriends(me))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void shouldReturnAllFriendshipsOfPlayer() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        Friendship f1 = Friendship.create(me, new PlayerId(UUID.randomUUID()), FriendshipStatus.ACCEPTED);

        when(loadFriendshipPort.findFriendshipsInvolvingPlayer(me))
                .thenReturn(List.of(f1));

        // Act
        List<Friendship> result = useCase.playerFriendships(me);

        // Assert
        assertThat(result).containsExactly(f1);
    }

    @Test
    void shouldReturnAllPlayers() {
        // Arrange
        Player p1 = Player.create(new Username("Allan"), new Email("a@example.com"));
        Player p2 = Player.create(new Username("Berta"), new Email("b@example.com"));
        when(loadPlayerPort.findAllPlayers()).thenReturn(List.of(p1, p2));

        // Act
        List<Player> result = useCase.allPlayers();

        // Assert
        assertThat(result).containsExactly(p1, p2);
    }

    @Test
    void shouldReturnPendingFriendRequests() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        Friendship f1 = Friendship.createPending(new PlayerId(UUID.randomUUID()), me);

        when(loadFriendshipPort.findPendingFriendRequestsForPlayer(me))
                .thenReturn(List.of(f1));

        // Act
        List<Friendship> result = useCase.pendingFriendRequests(me);

        // Assert
        assertThat(result).containsExactly(f1);
    }

    @Test
    void shouldReturnPlayerProfileWhenPlayerExists() {
        // Arrange
        PlayerId id = new PlayerId(UUID.randomUUID());
        Player player = Player.create(new Username("Test"), new Email("test@example.com"));

        when(loadPlayerPort.findByPlayerId(id)).thenReturn(Optional.of(player));

        // Act
        Player result = useCase.playerProfile(id);

        // Assert
        assertThat(result).isEqualTo(player);
    }

    @Test
    void shouldThrowPlayerNotFoundWhenPlayerDoesNotExist() {
        // Arrange
        PlayerId id = new PlayerId(UUID.randomUUID());
        when(loadPlayerPort.findByPlayerId(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> useCase.playerProfile(id))
                .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void shouldReturnPlayersWithConnectionStatus() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        PlayerId other = new PlayerId(UUID.randomUUID());

        Player pMe = Player.retrieve(me, new Username("Me11"), new Email("me@example.com"), LocalDateTime.now(), List.of());
        Player pOther = Player.retrieve(other, new Username("Other"), new Email("other@example.com"), LocalDateTime.now(), List.of());

        when(loadPlayerPort.findAllPlayers()).thenReturn(List.of(pMe, pOther));

        Friendship friendship = Friendship.create(me, other, FriendshipStatus.ACCEPTED);
        when(loadFriendshipPort.findFriendshipsInvolvingPlayer(me))
                .thenReturn(List.of(friendship));

        // Act
        List<PlayerWithStatus> result = useCase.allPlayersWithStatus(me);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().isConnected()).isTrue();
        assertThat(result.getFirst().player()).isEqualTo(pOther);
    }

    @Test
    void shouldReturnPlayersWithNotConnectedStatus() {
        // Arrange
        PlayerId me = new PlayerId(UUID.randomUUID());
        PlayerId other = new PlayerId(UUID.randomUUID());

        Player pMe = Player.retrieve(me, new Username("Me11"), new Email("me@example.com"), LocalDateTime.now(), List.of());
        Player pOther = Player.retrieve(other, new Username("Other"), new Email("other@example.com"),  LocalDateTime.now(), List.of());

        when(loadPlayerPort.findAllPlayers()).thenReturn(List.of(pMe, pOther));

        when(loadFriendshipPort.findFriendshipsInvolvingPlayer(me))
                .thenReturn(List.of()); // No friendships

        // Act
        List<PlayerWithStatus> result = useCase.allPlayersWithStatus(me);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().isConnected()).isFalse();
    }
}
