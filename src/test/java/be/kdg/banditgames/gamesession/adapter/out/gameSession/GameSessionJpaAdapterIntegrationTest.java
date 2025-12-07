package be.kdg.banditgames.gamesession.adapter.out.gameSession;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsJpaRepository;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import jakarta.transaction.Transactional;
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
@Transactional
class GameSessionJpaAdapterIntegrationTest {

    @Autowired
    private GameSessionJpaAdapter sut;

    @Autowired
    private GameSessionJpaRepository sessionRepository;

    @Autowired
    private SessionPlayerStatsJpaRepository statsRepository;

    @AfterEach
    void tearDown() {
        statsRepository.deleteAll();
        sessionRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveGameSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        GameSession savedSession = sut.save(session);
        Optional<GameSession> retrievedSession = sut.getById(savedSession.id());

        //Assert
        assertTrue(retrievedSession.isPresent());
        assertEquals(savedSession.id(), retrievedSession.get().id());
        assertEquals(gameId, retrievedSession.get().gameId());
        assertEquals(2, retrievedSession.get().playerIds().size());
    }

    @Test
    void shouldSavePlayerStats() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(playerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        session.recordPlayerAction(playerId, 100, 5);

        //Act
        GameSession savedSession = sut.save(session);
        Optional<GameSession> retrievedSession = sut.getById(savedSession.id());

        //Assert
        assertTrue(retrievedSession.isPresent());
        assertEquals(100, retrievedSession.get().playerStats().get(playerId).score());
        assertEquals(5, retrievedSession.get().playerStats().get(playerId).kills());
    }

    @Test
    void shouldReturnEmptyWhenSessionNotFound() {
        //Arrange
        GameSessionId nonExistentId = GameSessionId.generate();

        //Act
        Optional<GameSession> result = sut.getById(nonExistentId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindInProgressSessionByGameAndPlayer() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(playerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        sut.save(session);

        //Act
        Optional<GameSession> result = sut.getInProgressSessionByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(gameId, result.get().gameId());
        assertTrue(result.get().playerIds().contains(playerId));
        assertEquals(GameSessionStatus.IN_PROGRESS, result.get().status());
    }

    @Test
    void shouldNotFindCompletedSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(playerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        session.complete(playerId);
        sut.save(session);

        //Act
        Optional<GameSession> result = sut.getInProgressSessionByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenPlayerNotInAnySession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();

        //Act
        Optional<GameSession> result = sut.getInProgressSessionByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUpdateExistingSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID winnerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        GameSession savedSession = sut.save(session);

        //Act
        savedSession.complete(winnerId);
        GameSession updatedSession = sut.save(savedSession);
        Optional<GameSession> retrievedSession = sut.getById(updatedSession.id());

        //Assert
        assertTrue(retrievedSession.isPresent());
        assertEquals(GameSessionStatus.COMPLETED, retrievedSession.get().status());
        assertNotNull(retrievedSession.get().endedAt());
    }
}