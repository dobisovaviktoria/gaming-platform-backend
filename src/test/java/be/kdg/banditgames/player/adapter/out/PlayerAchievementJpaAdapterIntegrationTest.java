package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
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
        assertThat(found.get().getPlayerId()).isEqualTo(playerId);
        assertThat(found.get().getAchievementId()).isEqualTo(achievementId);
    }

    @Test
    void testFindByPlayerId() {
        // Act
        List<PlayerAchievementProgress> progressList = playerAchievementJpaAdapter.findByPlayerId(playerId);

        // Assert
        assertThat(progressList).hasSize(1);
        assertThat(progressList.getFirst().getAchievementId()).isEqualTo(achievementId);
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
        assertThat(saved.getAchievementId()).isEqualTo(newAchievementId);
        assertThat(found).isPresent();
    }
}
