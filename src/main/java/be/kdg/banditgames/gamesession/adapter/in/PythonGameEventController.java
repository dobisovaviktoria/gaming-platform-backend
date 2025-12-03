//package be.kdg.banditgames.gamesession.adapter.in;
//
//import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
//import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
//import be.kdg.banditgames.gamesession.domain.event.PythonGameCompleteEvent;
//import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/game-events")
//
//public class PythonGameEventController {
//
//    private static final Logger log = LoggerFactory.getLogger(PythonGameEventController.class);
//
//    private final PlayerStatsRepositoryPort statsRepo;
//    private final EvaluateAchievementsUseCase evaluateAchievements;
//
//    public PythonGameEventController(PlayerStatsRepositoryPort statsRepo,
//                                     EvaluateAchievementsUseCase evaluateAchievements) {
//        this.statsRepo = statsRepo;
//        this.evaluateAchievements = evaluateAchievements;
//    }
//
//    @PostMapping("/python-game-complete")
//
//    public ResponseEntity<Void> handlePythonGameComplete(@RequestBody PythonGameCompleteEvent event) {
//        log.info("Received Python game completion: pythonGameId={}, isDraw={}, winnerId={}",
//                event.pythonGameId(), event.isDraw(), event.winnerId());
//
//        try {
//            if (event.isDraw()) {
//                handleDraw(event);
//            } else if (event.winnerId() != null) {
//                handleWin(event);
//                handleLoss(event);
//            }
//
//            log.info("Successfully processed Python game completion");
//            return ResponseEntity.ok().build();
//
//        } catch (Exception e) {
//            log.error("Error processing Python game completion", e);
//            return ResponseEntity.status(500).build();
//        }
//    }
//
//    private void handleWin(PythonGameCompleteEvent event) {
//        try {
//            PlayerGameStats currentStats = statsRepo.getStats(event.winnerId(), event.gameId());
//
//            int score = (Integer) event.winnerStats().get("score");
//            int kills = (Integer) event.winnerStats().get("kills");
//            boolean isPerfect = (Boolean) event.winnerStats().get("isPerfect");
//
//            PlayerGameStats updatedStats = currentStats.withWin(score, kills, isPerfect);
//            statsRepo.saveStats(event.winnerId(), event.gameId(), updatedStats);
//
//            evaluateAchievements.evaluateAchievements(event.winnerId(), event.gameId(), updatedStats);
//
//            log.info("Successfully recorded win for player {}", event.winnerId());
//        } catch (Exception e) {
//            log.error("Error recording win for player {}", event.winnerId(), e);
//            throw e;
//        }
//    }
//
//    private void handleLoss(PythonGameCompleteEvent event) {
//        try {
//            PlayerGameStats currentStats = statsRepo.getStats(event.loserId(), event.gameId());
//
//            PlayerGameStats updatedStats = currentStats.withLoss();
//            statsRepo.saveStats(event.loserId(), event.gameId(), updatedStats);
//
//            log.info("Successfully recorded loss for player {}", event.loserId());
//        } catch (Exception e) {
//            log.error("Error recording loss for player {}", event.loserId(), e);
//            throw e;
//        }
//    }
//
//    private void handleDraw(PythonGameCompleteEvent event) {
//        try {
//            PlayerGameStats statsX = statsRepo.getStats(event.playerXId(), event.gameId());
//            PlayerGameStats updatedStatsX = statsX.withDraw();
//            statsRepo.saveStats(event.playerXId(), event.gameId(), updatedStatsX);
//
//            PlayerGameStats statsO = statsRepo.getStats(event.playerOId(), event.gameId());
//            PlayerGameStats updatedStatsO = statsO.withDraw();
//            statsRepo.saveStats(event.playerOId(), event.gameId(), updatedStatsO);
//
//            log.info("Successfully recorded draw for players {} and {}",
//                    event.playerXId(), event.playerOId());
//        } catch (Exception e) {
//            log.error("Error recording draw", e);
//            throw e;
//        }
//    }
//}
