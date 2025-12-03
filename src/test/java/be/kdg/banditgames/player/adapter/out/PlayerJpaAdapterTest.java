package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.friendship.FriendshipJpaEntity;
import be.kdg.banditgames.player.adapter.out.friendship.FriendshipEntityMapper;
import be.kdg.banditgames.player.adapter.out.friendship.FriendshipJpaRepository;
import be.kdg.banditgames.player.adapter.out.player.PlayerJpaAdapter;
import be.kdg.banditgames.player.adapter.out.player.PlayerEntity;
import be.kdg.banditgames.player.adapter.out.player.PlayerEntityMapper;
import be.kdg.banditgames.player.adapter.out.player.PlayerRepository;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PlayerJpaAdapterTest {

    private final PlayerRepository playerRepo = mock(PlayerRepository.class);
    private final FriendshipJpaRepository friendshipRepo = mock(FriendshipJpaRepository.class);
    private final PlayerEntityMapper playerMapper = new PlayerEntityMapper();
    private final FriendshipEntityMapper friendshipMapper = new FriendshipEntityMapper();

    private final PlayerJpaAdapter adapter = new PlayerJpaAdapter(playerRepo, friendshipRepo, playerMapper, friendshipMapper);

    @Test
    void findByAuthIdShouldReturnPlayerIfExists() {
        // Arrange
        String authId = "auth1";
        PlayerEntity entity = new PlayerEntity();
        entity.setId(UUID.randomUUID());
        entity.setUsername("user");
        entity.setEmail("email@test.com");
        entity.setCreatedAt(LocalDateTime.now());

        when(playerRepo.findByAuthId(authId)).thenReturn(Optional.of(entity));

        // Act
        Optional<Player> result = adapter.findByAuthId(authId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().username().value()).isEqualTo("user");
    }

    @Test
    void findExistingFriendshipShouldReturnFriendshipIfExists() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        FriendshipJpaEntity entity = new FriendshipJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setRequesterId(id1);
        entity.setRecipientId(id2);
        entity.setStatus(FriendshipStatus.PENDING);
        entity.setCreatedAt(LocalDateTime.now());

        when(friendshipRepo.findByRequesterIdOrRecipientId(id1, id2)).thenReturn(List.of(entity));

        // Act
        Optional<Friendship> result = adapter.loadExistingFriendship(new PlayerId(id1), new PlayerId(id2));

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().requesterId().value()).isEqualTo(id1);
    }

    @Test
    void saveFriendshipShouldPersistFriendship() {
        // Arrange
        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID()),
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );

        // Act
        adapter.saveFriendship(friendship);

        // Assert
        verify(friendshipRepo).save(any());
    }

    @Test
    void updatePlayerShouldUpdateExistingEntity() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = new Player(playerId, new Username("Dilly"), new Email("dilly@gmail.com"), LocalDateTime.now(), List.of());
        PlayerEntity entity = new PlayerEntity();
        entity.setId(playerId.value());

        when(playerRepo.findById(playerId.value())).thenReturn(Optional.of(entity));

        // Act
        adapter.updatePlayer(player);

        // Assert
        verify(playerRepo).save(entity);
    }
}