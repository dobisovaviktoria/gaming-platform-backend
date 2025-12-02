package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Achievement;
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
class AchievementAdapterIntegrationTest {

    @Autowired
    private AchievementAdapter achievementAdapter;

    private Achievement testAchievement;

    @BeforeEach
    void setUp() {
        String criteriaJson = """
        {
            "type": "KILLS_COUNT",
            "threshold": 10
        }
        """;
        testAchievement = Achievement.create(
                UUID.randomUUID(),
                "game-123",
                "First Kill",
                "Get your first kill",
                criteriaJson
        );
        achievementAdapter.save(testAchievement);
    }

    @Test
    void testFindById() {
        // Act
        Optional<Achievement> found = achievementAdapter.findById(testAchievement.id());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("First Kill");
    }

    @Test
    void testFindByGameId() {
        // Act
        List<Achievement> achievements = achievementAdapter.findByGameId("game-123");

        // Assert
        assertThat(achievements).hasSize(1);
        assertThat(achievements.getFirst().description()).isEqualTo("Get your first kill");
    }

    @Test
    void testSaveNewAchievement() {
        // Arrange
        String criteriaJson = """
        {
            "type": "WINS_COUNT",
            "threshold": 10
        }
        """;
        UUID achievementId = UUID.randomUUID();
        Achievement newAchievement = Achievement.create(
                achievementId,
                "game-123",
                "Win 10 Games",
                "Win 10 games in total",
                criteriaJson
        );

        // Act
        Achievement saved = achievementAdapter.save(newAchievement);
        Optional<Achievement> found = achievementAdapter.findById(saved.id());

        // Assert
        assertThat(saved.id()).isEqualTo(achievementId);
        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("Win 10 Games");
    }
}
