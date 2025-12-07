package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerAchievementProgressTest {
    @Test
    void shouldCreateNewAchievementProgress() {
        PlayerId playerId = PlayerId.generate();
        String achievementId = UUID.randomUUID().toString();

        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(playerId, achievementId);

        assertNotNull(progress.id());
        assertEquals(playerId, progress.playerId());
        assertEquals(achievementId, progress.achievementId());
        assertFalse(progress.isUnlocked());
        assertNull(progress.unlockedAt());
    }

    @Test
    void shouldReconstituteAchievementProgress() {
        UUID id = UUID.randomUUID();
        PlayerId playerId = PlayerId.generate();
        String achievementId = UUID.randomUUID().toString();
        LocalDateTime unlockedAt = LocalDateTime.now();

        PlayerAchievementProgress progress = PlayerAchievementProgress.reconstitute(id, playerId, achievementId, true, unlockedAt);

        assertEquals(id, progress.id());
        assertTrue(progress.isUnlocked());
        assertEquals(unlockedAt, progress.unlockedAt());
    }

    @Test
    void shouldUnlockAchievement() {
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(PlayerId.generate(), UUID.randomUUID().toString());

        progress.unlock();

        assertTrue(progress.isUnlocked());
        assertNotNull(progress.unlockedAt());
    }

    @Test
    void shouldNotUnlockTwice() {
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(PlayerId.generate(), UUID.randomUUID().toString());
        progress.unlock();
        LocalDateTime firstUnlockedAt = progress.unlockedAt();

        progress.unlock();

        assertEquals(firstUnlockedAt, progress.unlockedAt());
    }
}
