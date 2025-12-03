package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsCommand;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.gamesession.domain.event.PythonGameCompleteEvent;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-events")
@PreAuthorize("hasAnyRole('player', 'developer')")

public class PythonGameEventController {

    private static final Logger log = LoggerFactory.getLogger(PythonGameEventController.class);

    private final SavePlayerStatsPort savePlayerStatsPort;
    private final LoadPlayerStatsPort loadPlayerStatsPort;
    private final EvaluateAchievementsUseCase evaluateAchievements;

    public PythonGameEventController(SavePlayerStatsPort savePlayerStatsPort,
                                     LoadPlayerStatsPort loadPlayerStatsPort,
                                     EvaluateAchievementsUseCase evaluateAchievements) {
        this.savePlayerStatsPort = savePlayerStatsPort;
        this.loadPlayerStatsPort = loadPlayerStatsPort;
        this.evaluateAchievements = evaluateAchievements;
    }

    @PostMapping("/python-game-complete")

    public ResponseEntity<Void> handlePythonGameComplete(@RequestBody PythonGameCompleteEvent event) {
        log.info("Received Python game completion: pythonGameId={}, isDraw={}, winnerId={}",
                event.pythonGameId(), event.isDraw(), event.winnerId());

        try {
            if (event.isDraw()) {
                handleDraw(event);
            } else if (event.winnerId() != null) {
                handleWin(event);
                handleLoss(event);
            }

            log.info("Successfully processed Python game completion");
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Error processing Python game completion", e);
            return ResponseEntity.status(500).build();
        }
    }

    private void handleWin(PythonGameCompleteEvent event) {
        try {
            PlayerGameStats currentStats = loadPlayerStatsPort.findStats(event.winnerId(), event.gameId());

            int score = (Integer) event.winnerStats().get("score");
            int kills = (Integer) event.winnerStats().get("kills");
            boolean isPerfect = (Boolean) event.winnerStats().get("isPerfect");

            PlayerGameStats updatedStats = currentStats.withWin(PlayerId.fromString(event.playerXId().toString()), GameId.fromString(event.gameId()), score, kills, isPerfect);
            savePlayerStatsPort.save(updatedStats);

            EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(event.winnerId(), UUID.fromString(event.gameId()), updatedStats);
            evaluateAchievements.evaluateAchievements(command);

            log.info("Successfully recorded win for player {}", event.winnerId());
        } catch (Exception e) {
            log.error("Error recording win for player {}", event.winnerId(), e);
            throw e;
        }
    }

    private void handleLoss(PythonGameCompleteEvent event) {
        try {
            PlayerGameStats currentStats = loadPlayerStatsPort.findStats(event.loserId(), event.gameId());

            PlayerGameStats updatedStats = currentStats.withLoss(PlayerId.fromString(event.playerXId().toString()), GameId.fromString(event.gameId()));
            savePlayerStatsPort.save(updatedStats);

            log.info("Successfully recorded loss for player {}", event.loserId());
        } catch (Exception e) {
            log.error("Error recording loss for player {}", event.loserId(), e);
            throw e;
        }
    }

    private void handleDraw(PythonGameCompleteEvent event) {
        try {
            PlayerGameStats statsX = loadPlayerStatsPort.findStats(event.playerXId(), event.gameId());
            PlayerGameStats updatedStatsX = statsX.withDraw(PlayerId.fromString(event.playerXId().toString()), GameId.fromString(event.gameId()));
            savePlayerStatsPort.save(updatedStatsX);

            PlayerGameStats statsO = loadPlayerStatsPort.findStats(event.playerOId(), event.gameId());
            PlayerGameStats updatedStatsO = statsO.withDraw(PlayerId.fromString(event.playerOId().toString()), GameId.fromString(event.gameId()));
            savePlayerStatsPort.save(updatedStatsO);

            log.info("Successfully recorded draw for players {} and {}",
                    event.playerXId(), event.playerOId());
        } catch (Exception e) {
            log.error("Error recording draw", e);
            throw e;
        }
    }
}
