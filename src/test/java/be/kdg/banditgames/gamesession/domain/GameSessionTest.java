package be.kdg.banditgames.gamesession.domain;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import be.kdg.banditgames.gamesession.domain.valueobject.SessionPlayerStats;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameSessionTest {

    @Test
    void createShouldCreateNewSession() {
        // Arrange
        String gameId = "game-123";
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();

        // Act
        GameSession session = GameSession.create(gameId, Arrays.asList(player1, player2));

        // Assert
        assertThat(session.id()).isNotNull();
        assertThat(session.gameId()).isEqualTo(gameId);
        assertThat(session.playerIds()).containsExactly(player1, player2);
        assertThat(session.status()).isEqualTo(GameSessionStatus.IN_PROGRESS);
        assertThat(session.startedAt()).isNotNull();
        assertThat(session.endedAt()).isNull();
    }

    @Test
    void recordPlayerActionShouldUpdateStats() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        GameSession session = GameSession.create("game-123", Arrays.asList(playerId));

        // Act
        session.recordPlayerAction(playerId, 100, 5);

        // Assert
        SessionPlayerStats stats = session.playerStats().get(playerId);
        assertThat(stats.score()).isEqualTo(100);
        assertThat(stats.kills()).isEqualTo(5);
    }

    @Test
    void recordPlayerActionShouldAccumulateStats() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        GameSession session = GameSession.create("game-123", Arrays.asList(playerId));

        // Act
        session.recordPlayerAction(playerId, 50, 3);
        session.recordPlayerAction(playerId, 75, 2);

        // Assert
        SessionPlayerStats stats = session.playerStats().get(playerId);
        assertThat(stats.score()).isEqualTo(125);
        assertThat(stats.kills()).isEqualTo(5);
    }

    @Test
    void recordPlayerActionShouldThrowExceptionWhenPlayerNotInSession() {
        // Arrange
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        GameSession session = GameSession.create("game-123", Arrays.asList(player1));

        // Act & Assert
        assertThatThrownBy(() -> session.recordPlayerAction(player2, 100, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Player not in this session");
    }

    @Test
    void completeShouldCompleteSessionAndReturnEvent() {
        // Arrange
        UUID winnerId = UUID.randomUUID();
        UUID loserId = UUID.randomUUID();
        GameSession session = GameSession.create("game-123", Arrays.asList(winnerId, loserId));
        session.recordPlayerAction(winnerId, 150, 10);

        // Act
        GameSessionCompletedEvent event = session.complete(winnerId);

        // Assert
        assertThat(session.status()).isEqualTo(GameSessionStatus.COMPLETED);
        assertThat(session.endedAt()).isNotNull();
        assertThat(event.winnerId()).isEqualTo(winnerId);
        assertThat(event.gameId()).isEqualTo("game-123");
        assertThat(event.winnerStats()).containsKey("score");
        assertThat(event.winnerStats()).containsKey("kills");
    }

    @Test
    void completeShouldThrowExceptionWhenAlreadyCompleted() {
        // Arrange
        UUID winnerId = UUID.randomUUID();
        GameSession session = GameSession.create("game-123", Arrays.asList(winnerId));
        session.complete(winnerId);

        // Act & Assert
        assertThatThrownBy(() -> session.complete(winnerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Session already completed");
    }
}