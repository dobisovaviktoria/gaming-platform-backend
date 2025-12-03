package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.game.GameJpaEntity;
import be.kdg.banditgames.game.adapter.out.game.GameEntityMapper;
import be.kdg.banditgames.game.domain.Game;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameJpaEntityMapperTest {

    private final GameEntityMapper mapper = new GameEntityMapper();

    @Test
    void toDomainAndBackShouldPreserveFields() {
        // Arrange
        var uuid = UUID.randomUUID();
        var entity = new GameJpaEntity();
        entity.setId(uuid);
        entity.setMaxPlayers(5);
        entity.setDescription("good");
        entity.setAvailable(true);

        // Act
        Game domain = mapper.toDomain(entity);
        GameJpaEntity back = mapper.toEntity(domain);

        // Assert
        assertThat(domain.maxPlayers()).isEqualTo(5);
        assertThat(domain.description()).isEqualTo("good");
        assertThat(domain.isAvailable()).isTrue();
        assertThat(domain.id()).isEqualTo(new GameId(uuid));

        assertThat(back.getId()).isEqualTo(uuid);
        assertThat(back.getMaxPlayers()).isEqualTo(5);
        assertThat(back.getDescription()).isEqualTo("good");
        assertThat(back.isAvailable()).isTrue();
    }
}