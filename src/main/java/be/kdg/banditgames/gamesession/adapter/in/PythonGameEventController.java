package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.gamesession.domain.event.PythonGameCompleteEvent;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@PermitAll
@RequestMapping("/api/game-events")
public class PythonGameEventController {

    private static final Logger log = LoggerFactory.getLogger(PythonGameEventController.class);

    private final PlayerStatsRepositoryPort statsRepo;
    private final EvaluateAchievementsUseCase evaluateAchievements;

    public PythonGameEventController(PlayerStatsRepositoryPort statsRepo,
                                     EvaluateAchievementsUseCase evaluateAchievements) {
        this.statsRepo = statsRepo;
        this.evaluateAchievements = evaluateAchievements;
    }

    @PostMapping("/python-game-complete")
    public ResponseEntity<Void> handlePythonGameComplete(@RequestBody PythonGameCompleteEvent event) {
        log.info("Received Python game completion: pythonGameId={}, winnerId={}",
                event.pythonGameId(), event.winnerId());

        try {
            PlayerGameStats currentStats = statsRepo.getStats(event.winnerId(), event.gameId());

            int score = (Integer) event.winnerStats().get("score");
            int kills = (Integer) event.winnerStats().get("kills");
            boolean isPerfect = (Boolean) event.winnerStats().get("isPerfect");

            PlayerGameStats updatedStats = currentStats.withWin(score, kills, isPerfect);
            statsRepo.saveStats(event.winnerId(), event.gameId(), updatedStats);

            evaluateAchievements.evaluateAchievements(event.winnerId(), event.gameId(), updatedStats);

            log.info("Successfully processed Python game completion for player {}", event.winnerId());
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Error processing Python game completion", e);
            // Don't fail the Python game even if our backend fails
            return ResponseEntity.status(500).build();
        }
    }
}
