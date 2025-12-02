package be.kdg.banditgames.gamesession.adapter.out;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.SessionPlayerStats;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class GameSessionJpaAdapterIntegrationTest {

    @Autowired
    private GameSessionJpaAdapter gameSessionJpaAdapter;

    private GameSession testSession;
    private UUID player1;
    private UUID player2;

    @BeforeEach
    void setUp() {
        player1 = UUID.randomUUID();
        player2 = UUID.randomUUID();

        Map<UUID, SessionPlayerStats> stats = new HashMap<>();
        stats.put(player1, new SessionPlayerStats(100, 5));
        stats.put(player2, new SessionPlayerStats(200, 10));

        testSession = GameSession.reconstitute(
                GameSessionId.from(UUID.randomUUID()),
                "game-123",
                List.of(player1,  player2),
                LocalDateTime.now(),
                null,
                GameSessionStatus.IN_PROGRESS,
                stats
        );

        testSession = gameSessionJpaAdapter.save(testSession);
    }

    @Test
    void testSaveAndFindById() {
        // Act
        Optional<GameSession> found = gameSessionJpaAdapter.findById(testSession.getId());
        GameSession session = found.get();

        // Assert
        assertThat(found).isPresent();

        assertThat(session.getGameId()).isEqualTo("game-123");
        assertThat(session.getPlayerStats()).hasSize(2);
        assertThat(session.getPlayerStats().get(player1).score()).isEqualTo(100);
        assertThat(session.getPlayerStats().get(player2).kills()).isEqualTo(10);
    }

    @Test
    void testPlayerStatsPersistence() {
        // Act
        GameSession session = gameSessionJpaAdapter.findById(testSession.getId()).orElseThrow();
        Map<UUID, SessionPlayerStats> stats = session.getPlayerStats();

        // Assert
        assertThat(stats).containsKeys(player1, player2);
        assertThat(stats.get(player1).score()).isEqualTo(100);
        assertThat(stats.get(player2).kills()).isEqualTo(10);
    }
}
