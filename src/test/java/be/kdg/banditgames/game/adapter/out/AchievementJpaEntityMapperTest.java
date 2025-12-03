package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.achievement.AchievementJpaEntity;
import be.kdg.banditgames.game.adapter.out.achievement.AchievementEntityMapper;
import be.kdg.banditgames.game.domain.Achievement;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AchievementJpaEntityMapperTest {

    private final AchievementEntityMapper mapper = new AchievementEntityMapper();

    @Test
    void toDomainAndBackShouldPreserveFields() {
        //Arrange
        var id = UUID.randomUUID();
        var entity = new AchievementJpaEntity(id, "game-1", "Name", "Desc", "{\"type\":\"WINS_COUNT\",\"threshold\":2}");

        // Act
        Achievement domain = mapper.toDomain(entity);
        AchievementJpaEntity back = mapper.toEntity(domain);

        // Assert
        assertThat(domain.gameId()).isEqualTo("game-1");
        assertThat(domain.name()).isEqualTo("Name");
        assertThat(domain.description()).isEqualTo("Desc");
        assertThat(domain.id()).isEqualTo(id);
        assertThat(domain.criteria()).contains("WINS_COUNT");

        assertThat(back.getId()).isEqualTo(id);
        assertThat(back.getGameId()).isEqualTo("game-1");
        assertThat(back.getName()).isEqualTo("Name");
        assertThat(back.getDescription()).isEqualTo("Desc");
        assertThat(back.getCriteria()).contains("WINS_COUNT");
    }

    @Test
    void toDomainGeneratesIdWhenNull() {
        // Arrange
        var entity = new AchievementJpaEntity(null, "game-2", "Name2", null, "{\"type\":\"PERFECT_GAME\"}");

        // Act
        Achievement domain = mapper.toDomain(entity);

        //Assert
        assertThat(domain.id()).isNotNull();
        assertThat(domain.gameId()).isEqualTo("game-2");
    }
}