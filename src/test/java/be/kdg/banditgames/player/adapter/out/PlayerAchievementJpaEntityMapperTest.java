package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementEntity;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementEntityMapper;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerAchievementJpaEntityMapperTest {

    private final PlayerAchievementEntityMapper mapper = new PlayerAchievementEntityMapper();

    @Test
    void toDomainShouldMapEntityToDomain() {
        // Arrange
        PlayerAchievementEntity entity = new PlayerAchievementEntity(UUID.randomUUID(), UUID.randomUUID(), "achv1", true, LocalDateTime.now());

        // Act
        PlayerAchievementProgress domain = mapper.toDomain(entity);

        // Assert
        assertThat(domain.achievementId()).isEqualTo(entity.getAchievementId());
        assertThat(domain.isUnlocked()).isTrue();
    }

    @Test
    void toEntityShouldMapDomainToEntity() {
        // Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.reconstitute(
                UUID.randomUUID(),
                new PlayerId(UUID.randomUUID()),
                "achv2",
                false,
                null
        );

        // Act
        PlayerAchievementEntity entity = mapper.toEntity(progress);

        // Assert
        assertThat(entity.getAchievementId()).isEqualTo(progress.achievementId());
        assertThat(entity.isUnlocked()).isFalse();
    }
}