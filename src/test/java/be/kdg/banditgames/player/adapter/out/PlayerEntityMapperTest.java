package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.player.PlayerEntity;
import be.kdg.banditgames.player.adapter.out.player.PlayerEntityMapper;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerEntityMapperTest {

    private final PlayerEntityMapper mapper = new PlayerEntityMapper();

    @Test
    void toDomainShouldMapEntityToDomain() {
        // Arrange
        PlayerEntity entity = new PlayerEntity();
        UUID playerId = UUID.randomUUID();
        entity.setId(playerId);
        entity.setUsername("testUser");
        entity.setEmail("test@example.com");
        entity.setFavoriteGameIds(List.of(UUID.randomUUID(), UUID.randomUUID()));
        entity.setCreatedAt(LocalDateTime.now());

        // Act
        Player player = mapper.toDomain(entity);

        // Assert
        assertThat(player.id().value()).isEqualTo(playerId);
        assertThat(player.username().value()).isEqualTo("testUser");
        assertThat(player.email().value()).isEqualTo("test@example.com");
        assertThat(player.favoriteGames()).hasSize(2);
    }

    @Test
    void toEntityShouldMapDomainToEntity() {
        // Arrange
        Player player = new Player(
                new PlayerId(UUID.randomUUID()),
                new Username("user123"),
                new Email("user@example.com"),
                LocalDateTime.now(),
                List.of(new GameId(UUID.randomUUID()), new GameId(UUID.randomUUID()))
        );

        // Act
        PlayerEntity entity = mapper.toEntity(player);

        // Assert
        assertThat(entity.getUsername()).isEqualTo("user123");
        assertThat(entity.getEmail()).isEqualTo("user@example.com");
        assertThat(entity.getFavoriteGameIds()).hasSize(2);
    }
}