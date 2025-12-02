package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameEntityMapperTest {

    private final GameEntityMapper mapper = new GameEntityMapper();

    @Test
    void toDomainAndBackShouldPreserveFields() {
        // Arrange
        var uuid = UUID.randomUUID();
        var entity = new GameEntity();
        entity.setId(uuid);
        entity.setMaxPlayers(5);
        entity.setDescription("good");
        entity.setAvailable(true);

        // Act
        Game domain = mapper.toDomain(entity);
        GameEntity back = mapper.toEntity(domain);

        // Assert
        assertThat(domain.getMaxPlayers()).isEqualTo(5);
        assertThat(domain.getDescription()).isEqualTo("good");
        assertThat(domain.isAvailable()).isTrue();
        assertThat(domain.getId()).isEqualTo(new GameId(uuid));

        assertThat(back.getId()).isEqualTo(uuid);
        assertThat(back.getMaxPlayers()).isEqualTo(5);
        assertThat(back.getDescription()).isEqualTo("good");
        assertThat(back.isAvailable()).isTrue();
    }
}