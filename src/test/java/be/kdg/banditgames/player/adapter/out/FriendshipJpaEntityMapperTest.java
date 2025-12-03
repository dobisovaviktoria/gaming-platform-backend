package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.friendship.FriendshipJpaEntity;
import be.kdg.banditgames.player.adapter.out.friendship.FriendshipEntityMapper;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FriendshipJpaEntityMapperTest {

    private final FriendshipEntityMapper mapper = new FriendshipEntityMapper();

    @Test
    void toDomainShouldMapEntityToDomain() {
        // Arrange
        FriendshipJpaEntity entity = new FriendshipJpaEntity();
        UUID id = UUID.randomUUID();
        entity.setId(id);
        entity.setRequesterId(UUID.randomUUID());
        entity.setRecipientId(UUID.randomUUID());
        entity.setStatus(FriendshipStatus.PENDING);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        // Act
        Friendship domain = mapper.toDomain(entity);

        // Assert
        assertThat(domain.id().value()).isEqualTo(id);
        assertThat(domain.status()).isEqualTo(FriendshipStatus.PENDING);
    }

    @Test
    void toEntityShouldMapDomainToEntity() {
        // Arrange
        Friendship domain = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID()),
                FriendshipStatus.ACCEPTED,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // Act
        FriendshipJpaEntity entity = mapper.toEntity(domain);

        // Assert
        assertThat(entity.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(entity.getId()).isEqualTo(domain.id().value());
    }
}