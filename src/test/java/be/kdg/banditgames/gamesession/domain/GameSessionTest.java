package be.kdg.banditgames.gamesession.domain;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import be.kdg.banditgames.gamesession.domain.valueobject.SessionPlayerStats;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {

    @Test
    void shouldCreateGameSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());

        //Act
        GameSession session = GameSession.create(gameId, playerIds);

        //Assert
        assertNotNull(session);
        assertNotNull(session.id());
        assertEquals(gameId, session.gameId());
        assertEquals(2, session.playerIds().size());
        assertEquals(GameSessionStatus.IN_PROGRESS, session.status());
        assertNotNull(session.startedAt());
        assertNull(session.endedAt());
    }

    @Test
    void shouldInitializePlayerStatsOnCreation() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        List<UUID> playerIds = List.of(player1, player2);

        //Act
        GameSession session = GameSession.create(gameId, playerIds);

        //Assert
        assertEquals(2, session.playerStats().size());
        assertEquals(0, session.playerStats().get(player1).score());
        assertEquals(0, session.playerStats().get(player2).score());
    }

    @Test
    void shouldRecordPlayerAction() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(playerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        session.recordPlayerAction(playerId, 50, 3);

        //Assert
        SessionPlayerStats stats = session.playerStats().get(playerId);
        assertEquals(50, stats.score());
        assertEquals(3, stats.kills());
    }

    @Test
    void shouldAccumulatePlayerStats() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID playerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(playerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        session.recordPlayerAction(playerId, 50, 3);
        session.recordPlayerAction(playerId, 30, 2);

        //Assert
        SessionPlayerStats stats = session.playerStats().get(playerId);
        assertEquals(80, stats.score());
        assertEquals(5, stats.kills());
    }

    @Test
    void shouldNotRecordActionForNonExistentPlayer() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        UUID nonExistentPlayer = UUID.randomUUID();

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                session.recordPlayerAction(nonExistentPlayer, 50, 3)
        );
    }

    @Test
    void shouldCompleteSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID winnerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        session.recordPlayerAction(winnerId, 150, 10);

        //Act
        GameSessionCompletedEvent event = session.complete(winnerId);

        //Assert
        assertEquals(GameSessionStatus.COMPLETED, session.status());
        assertNotNull(session.endedAt());
        assertNotNull(event);
        assertEquals(session.id().value(), event.sessionId());
        assertEquals(winnerId, event.winnerId());
        assertEquals(gameId, event.gameId());
    }

    @Test
    void shouldNotCompleteAlreadyCompletedSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID winnerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        session.complete(winnerId);

        //Act & Assert
        assertThrows(IllegalStateException.class, () ->
                session.complete(winnerId)
        );
    }

    @Test
    void shouldNotCompleteWithNonParticipantWinner() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        UUID nonParticipant = UUID.randomUUID();

        //Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                session.complete(nonParticipant)
        );
        assertTrue(exception.getMessage().contains("Valid players:"));
    }

    @Test
    void shouldCompleteSessionWithDraw() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        GameSessionCompletedEvent event = session.complete(null);

        //Assert
        assertEquals(GameSessionStatus.COMPLETED, session.status());
        assertNotNull(session.endedAt());
        assertNull(event.winnerId());
        assertTrue(event.winnerStats().isEmpty());
    }

    @Test
    void shouldReconstituteGameSession() {
        //Arrange
        GameSessionId id = GameSessionId.generate();
        String gameId = UUID.randomUUID().toString();
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        List<UUID> playerIds = List.of(player1, player2);
        LocalDateTime startedAt = LocalDateTime.now().minusHours(1);
        LocalDateTime endedAt = LocalDateTime.now();
        Map<UUID, SessionPlayerStats> stats = new HashMap<>();
        stats.put(player1, new SessionPlayerStats(100, 5));
        stats.put(player2, new SessionPlayerStats(50, 2));

        //Act
        GameSession session = GameSession.reconstitute(
                id, gameId, playerIds, startedAt, endedAt, GameSessionStatus.COMPLETED, stats
        );

        //Assert
        assertEquals(id, session.id());
        assertEquals(gameId, session.gameId());
        assertEquals(2, session.playerIds().size());
        assertEquals(GameSessionStatus.COMPLETED, session.status());
        assertEquals(startedAt, session.startedAt());
        assertEquals(endedAt, session.endedAt());
        assertEquals(100, session.playerStats().get(player1).score());
        assertEquals(50, session.playerStats().get(player2).score());
    }

    @Test
    void shouldReturnUnmodifiablePlayerList() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        List<UUID> returnedPlayers = session.playerIds();

        //Act & Assert
        assertThrows(UnsupportedOperationException.class, () ->
                returnedPlayers.add(UUID.randomUUID())
        );
    }

    @Test
    void shouldReturnUnmodifiableStatsMap() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);

        //Act
        Map<UUID, SessionPlayerStats> returnedStats = session.playerStats();

        //Act & Assert
        assertThrows(UnsupportedOperationException.class, () ->
                returnedStats.put(UUID.randomUUID(), SessionPlayerStats.initial())
        );
    }

    @Test
    void shouldIncludeWinnerStatsInCompletionEvent() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        UUID winnerId = UUID.randomUUID();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());
        GameSession session = GameSession.create(gameId, playerIds);
        session.recordPlayerAction(winnerId, 150, 10);

        //Act
        GameSessionCompletedEvent event = session.complete(winnerId);

        //Assert
        assertNotNull(event.winnerStats());
        assertEquals(150, event.winnerStats().get("score"));
        assertEquals(10, event.winnerStats().get("kills"));
        assertTrue((Boolean) event.winnerStats().get("isPerfect"));
    }
}