package be.kdg.banditgames.player.domain.model;

import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerAchievementProgressTest {

    @Test
    void newProgressShouldCreateUnlockedProgress() {
        // Arrange
        PlayerId playerId = PlayerId.generate();
        String achievementId = UUID.randomUUID().toString();

        // Act
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(playerId, achievementId);

        // Assert
        assertThat(progress.id()).isNotNull();
        assertThat(progress.playerId()).isEqualTo(playerId);
        assertThat(progress.achievementId()).isEqualTo(achievementId);
        assertThat(progress.isUnlocked()).isFalse();
        assertThat(progress.unlockedAt()).isNull();
    }

    @Test
    void unlockShouldUnlockAchievement() {
        // Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(
                PlayerId.generate(),
                UUID.randomUUID().toString()
        );

        // Act
        progress.unlock();

        // Assert
        assertThat(progress.isUnlocked()).isTrue();
        assertThat(progress.unlockedAt()).isNotNull();
        assertThat(progress.unlockedAt()).isBefore(LocalDateTime.now().plusSeconds(1));
    }

    @Test
    void unlockShouldBeIdempotent() {
        // Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(
                PlayerId.generate(),
                UUID.randomUUID().toString()
        );
        progress.unlock();
        LocalDateTime firstUnlockTime = progress.unlockedAt();

        // Act
        progress.unlock();

        // Assert
        assertThat(progress.unlockedAt()).isEqualTo(firstUnlockTime);
    }

    @Test
    void reconstituteShouldCreateProgressWithGivenState() {
        // Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId = PlayerId.generate();
        String achievementId = UUID.randomUUID().toString();
        LocalDateTime unlockedAt = LocalDateTime.now();

        // Act
        PlayerAchievementProgress progress = PlayerAchievementProgress.reconstitute(
                id, playerId, achievementId, true, unlockedAt
        );

        // Assert
        assertThat(progress.id()).isEqualTo(id);
        assertThat(progress.playerId()).isEqualTo(playerId);
        assertThat(progress.achievementId()).isEqualTo(achievementId);
        assertThat(progress.isUnlocked()).isTrue();
        assertThat(progress.unlockedAt()).isEqualTo(unlockedAt);
    }
}