package be.kdg.banditgames.messaging;


import be.kdg.banditgames.config.RabbitMQConfig;
import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GameCompletionConsumer {

    private static final Logger log = LoggerFactory.getLogger(GameCompletionConsumer.class);

    private final PlayerStatsRepositoryPort statsRepo;
    private final EvaluateAchievementsUseCase evaluateAchievements;

    public GameCompletionConsumer(PlayerStatsRepositoryPort statsRepo,
                                  EvaluateAchievementsUseCase evaluateAchievements) {
        this.statsRepo = statsRepo;
        this.evaluateAchievements = evaluateAchievements;
    }

    @RabbitListener(queues = RabbitMQConfig.GAME_COMPLETION_QUEUE)
    public void handleGameCompletion(GameCompletionMessage message) {
        log.info("Received game completion from RabbitMQ: pythonGameId={}, isDraw={}, winnerId={}",
                message.pythonGameId(), message.isDraw(), message.winnerId());

        try {
            UUID gameId = UUID.fromString(message.gameId());

            if (message.isDraw()) {
                handleDraw(message, gameId);
            } else if (message.winnerId() != null) {
                handleWin(message, gameId);
                handleLoss(message, gameId);
            }

            log.info("Successfully processed game completion from RabbitMQ");

        } catch (Exception e) {
            log.error("Error processing game completion from RabbitMQ", e);
            throw e; // RabbitMQ will retry based on configuration
        }
    }

    private void handleWin(GameCompletionMessage message, UUID gameId) {
        try {
            UUID winnerId = UUID.fromString(message.winnerId());
            PlayerGameStats currentStats = statsRepo.getStats(winnerId, String.valueOf(gameId));

            int score = (Integer) message.winnerStats().get("score");
            int kills = (Integer) message.winnerStats().get("kills");
            boolean isPerfect = (Boolean) message.winnerStats().get("isPerfect");

            PlayerGameStats updatedStats = currentStats.withWin(score, kills, isPerfect);
            statsRepo.saveStats(winnerId, String.valueOf(gameId), updatedStats);

            evaluateAchievements.evaluateAchievements(winnerId, String.valueOf(gameId), updatedStats);

            log.info("Successfully recorded win for player {}", winnerId);
        } catch (Exception e) {
            log.error("Error recording win for player {}", message.winnerId(), e);
            throw e;
        }
    }

    private void handleLoss(GameCompletionMessage message, UUID gameId) {
        try {
            UUID loserId = UUID.fromString(message.loserId());
            PlayerGameStats currentStats = statsRepo.getStats(loserId, String.valueOf(gameId));

            PlayerGameStats updatedStats = currentStats.withLoss();
            statsRepo.saveStats(loserId, String.valueOf(gameId), updatedStats);

            log.info("Successfully recorded loss for player {}", loserId);
        } catch (Exception e) {
            log.error("Error recording loss for player {}", message.loserId(), e);
            throw e;
        }
    }

    private void handleDraw(GameCompletionMessage message, UUID gameId) {
        try {
            UUID playerXId = UUID.fromString(message.playerXId());
            UUID playerOId = UUID.fromString(message.playerOId());

            PlayerGameStats statsX = statsRepo.getStats(playerXId, String.valueOf(gameId));
            PlayerGameStats updatedStatsX = statsX.withDraw();
            statsRepo.saveStats(playerXId, String.valueOf(gameId), updatedStatsX);

            PlayerGameStats statsO = statsRepo.getStats(playerOId, String.valueOf(gameId));
            PlayerGameStats updatedStatsO = statsO.withDraw();
            statsRepo.saveStats(playerOId, String.valueOf(gameId), updatedStatsO);

            log.info("Successfully recorded draw for players {} and {}", playerXId, playerOId);
        } catch (Exception e) {
            log.error("Error recording draw", e);
            throw e;
        }
    }
}