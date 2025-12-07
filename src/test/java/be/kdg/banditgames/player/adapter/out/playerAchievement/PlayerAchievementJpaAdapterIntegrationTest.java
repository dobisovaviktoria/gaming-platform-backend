package be.kdg.banditgames.player.adapter.out.playerAchievement;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
class PlayerAchievementJpaAdapterIntegrationTest {
    @Autowired
    private PlayerAchievementJpaAdapter sut;
    @Autowired
    private PlayerAchievementRepository achievementRepository;

    private PlayerId testPlayerId;
    private String testAchievementId;

    @BeforeEach
    void setUp() {
        testPlayerId = PlayerId.generate();
        testAchievementId = UUID.randomUUID().toString();
    }

    @AfterEach
    void tearDown() {
        achievementRepository.deleteAll();
    }

    @Test
    void shouldFindByPlayerIdAndAchievementId() {
        //Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        sut.save(progress);

        //Act
        Optional<PlayerAchievementProgress> result = sut.findByPlayerIdAndAchievementId(testPlayerId, testAchievementId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(testAchievementId, result.get().achievementId());
    }

    @Test
    void shouldFindByPlayerId() {
        //Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        sut.save(progress);

        //Act
        List<PlayerAchievementProgress> result = sut.findByPlayerId(testPlayerId);

        //Assert
        assertEquals(1, result.size());
    }

    @Test
    void shouldSaveAchievementProgress() {
        //Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);

        //Act
        PlayerAchievementProgress saved = sut.save(progress);

        //Assert
        assertNotNull(saved.id());
        assertTrue(sut.findByPlayerIdAndAchievementId(testPlayerId, testAchievementId).isPresent());
    }

    @Test
    void shouldUpdateUnlockedAchievement() {
        //Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        sut.save(progress);

        //Act
        progress.unlock();
        PlayerAchievementProgress updated = sut.save(progress);

        //Assert
        assertTrue(updated.isUnlocked());
        assertNotNull(updated.unlockedAt());
    }

    @Test
    void shouldNotFindAchievementForUnknownPlayer() {
        // Arrange
        PlayerId unknownPlayer = PlayerId.generate();

        // Act
        List<PlayerAchievementProgress> result = sut.findByPlayerId(unknownPlayer);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotFindAchievementWithUnknownAchievementId() {
        // Arrange
        PlayerAchievementProgress progress =
                PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        sut.save(progress);

        // Act
        Optional<PlayerAchievementProgress> result =
                sut.findByPlayerIdAndAchievementId(testPlayerId, "non-existing-id");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnMultipleAchievementsForPlayer() {
        // Arrange
        PlayerAchievementProgress p1 =
                PlayerAchievementProgress.newProgress(testPlayerId, "A1");
        PlayerAchievementProgress p2 =
                PlayerAchievementProgress.newProgress(testPlayerId, "A2");

        sut.save(p1);
        sut.save(p2);

        // Act
        List<PlayerAchievementProgress> result = sut.findByPlayerId(testPlayerId);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void shouldNotResetUnlockTimestampWhenAlreadyUnlocked() {
        // Arrange
        PlayerAchievementProgress progress =
                PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);

        sut.save(progress);

        // Act
        progress.unlock();
        PlayerAchievementProgress firstSave = sut.save(progress);

        var firstUnlockTime = firstSave.unlockedAt();

        progress.unlock(); // attempt unlocking again
        PlayerAchievementProgress secondSave = sut.save(progress);

        // Assert
        assertEquals(firstUnlockTime, secondSave.unlockedAt());
    }

    @Test
    void shouldHandleSavingProgressForDifferentPlayersIndependently() {
        // Arrange
        PlayerId otherPlayer = PlayerId.generate();
        PlayerAchievementProgress p1 =
                PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        PlayerAchievementProgress p2 =
                PlayerAchievementProgress.newProgress(otherPlayer, testAchievementId);

        sut.save(p1);
        sut.save(p2);

        // Act
        List<PlayerAchievementProgress> resultPlayer1 = sut.findByPlayerId(testPlayerId);
        List<PlayerAchievementProgress> resultPlayer2 = sut.findByPlayerId(otherPlayer);

        // Assert
        assertEquals(1, resultPlayer1.size());
        assertEquals(1, resultPlayer2.size());
        assertNotEquals(resultPlayer1.getFirst().id(), resultPlayer2.getFirst().id());
    }

    @Test
    void shouldReturnEmptyWhenNoAchievementsSaved() {
        // Arrange
        achievementRepository.deleteAll();

        // Act
        List<PlayerAchievementProgress> result = sut.findByPlayerId(testPlayerId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleMultipleAchievementsWithSameAchievementIdForDifferentPlayers() {
        // Arrange
        PlayerId otherPlayer = PlayerId.generate();

        PlayerAchievementProgress p1 =
                PlayerAchievementProgress.newProgress(testPlayerId, testAchievementId);
        PlayerAchievementProgress p2 =
                PlayerAchievementProgress.newProgress(otherPlayer, testAchievementId);

        sut.save(p1);
        sut.save(p2);

        // Act
        Optional<PlayerAchievementProgress> result1 =
                sut.findByPlayerIdAndAchievementId(testPlayerId, testAchievementId);
        Optional<PlayerAchievementProgress> result2 =
                sut.findByPlayerIdAndAchievementId(otherPlayer, testAchievementId);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertNotEquals(result1.get().id(), result2.get().id());
    }
}