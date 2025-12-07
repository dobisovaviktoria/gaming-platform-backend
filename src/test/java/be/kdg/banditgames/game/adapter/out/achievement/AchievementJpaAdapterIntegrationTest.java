package be.kdg.banditgames.game.adapter.out.achievement;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class AchievementJpaAdapterIntegrationTest {

    @Autowired
    private AchievementJpaAdapter sut;

    @Autowired
    private AchievementJpaRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    void shouldSaveAndFindAchievement() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        Achievement achievement = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        //Act
        Achievement savedAchievement = sut.save(achievement);
        Optional<Achievement> foundAchievement = sut.findById(savedAchievement.id());

        //Assert
        assertTrue(foundAchievement.isPresent());
        assertEquals(savedAchievement.id(), foundAchievement.get().id());
        assertEquals("Winner", foundAchievement.get().name());
    }

    @Test
    void shouldFindAchievementsByGameId() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        Achievement achievement1 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );
        Achievement achievement2 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Master",
                "Win 10 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":10}"
        );
        sut.save(achievement1);
        sut.save(achievement2);

        //Act
        List<Achievement> achievements = sut.findByGameId(gameId);

        //Assert
        assertNotNull(achievements);
        assertEquals(2, achievements.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoAchievementsForGame() {
        //Arrange
        UUID nonExistentGameId = UUID.randomUUID();

        //Act
        List<Achievement> achievements = sut.findByGameId(nonExistentGameId);

        //Assert
        assertNotNull(achievements);
        assertTrue(achievements.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenAchievementNotFound() {
        //Arrange
        UUID nonExistentId = UUID.randomUUID();

        //Act
        Optional<Achievement> result = sut.findById(nonExistentId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldOnlyFindAchievementsForSpecificGame() {
        //Arrange
        UUID gameId1 = UUID.randomUUID();
        UUID gameId2 = UUID.randomUUID();
        Achievement achievement1 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId1),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );
        Achievement achievement2 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId2),
                "Master",
                "Win 10 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":10}"
        );
        sut.save(achievement1);
        sut.save(achievement2);

        //Act
        List<Achievement> achievementsForGame1 = sut.findByGameId(gameId1);

        //Assert
        assertEquals(1, achievementsForGame1.size());
        assertEquals("Winner", achievementsForGame1.get(0).name());
    }
}