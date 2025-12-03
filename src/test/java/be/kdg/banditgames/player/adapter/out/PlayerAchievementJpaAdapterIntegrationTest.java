package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementJpaAdapter;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlayerAchievementJpaAdapterIntegrationTest {

    @Autowired
    private PlayerAchievementJpaAdapter playerAchievementJpaAdapter;

    private PlayerId playerId;
    private String achievementId;

    @BeforeEach
    void setUp() {
        playerId = new PlayerId(UUID.randomUUID());
        achievementId = "achievement-123";

        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(
                playerId,
                achievementId
        );

        playerAchievementJpaAdapter.save(progress);
    }

    @Test
    void testFindByPlayerIdAndAchievementId() {
        // Act
        Optional<PlayerAchievementProgress> found = playerAchievementJpaAdapter.findByPlayerIdAndAchievementId(playerId, achievementId);

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().playerId()).isEqualTo(playerId);
        assertThat(found.get().achievementId()).isEqualTo(achievementId);
    }

    @Test
    void testFindByPlayerId() {
        // Act
        List<PlayerAchievementProgress> progressList = playerAchievementJpaAdapter.findByPlayerId(playerId);

        // Assert
        assertThat(progressList).hasSize(1);
        assertThat(progressList.getFirst().achievementId()).isEqualTo(achievementId);
    }

    @Test
    void testSaveNewProgress() {
        // Arrange
        String newAchievementId = "achievement-456";
        PlayerAchievementProgress newProgress = PlayerAchievementProgress.newProgress(playerId, newAchievementId);

        // Act
        PlayerAchievementProgress saved = playerAchievementJpaAdapter.save(newProgress);
        Optional<PlayerAchievementProgress> found = playerAchievementJpaAdapter.findByPlayerIdAndAchievementId(playerId, newAchievementId);

        // Assert
        assertThat(saved.achievementId()).isEqualTo(newAchievementId);
        assertThat(found).isPresent();
    }
}
