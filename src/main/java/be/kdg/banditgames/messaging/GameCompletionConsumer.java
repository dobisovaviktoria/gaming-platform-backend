package be.kdg.banditgames.messaging;


import be.kdg.banditgames.config.RabbitMQConfig;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionCommand;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GameCompletionConsumer {

    private static final Logger log = LoggerFactory.getLogger(GameCompletionConsumer.class);

    private final PlayerStatsUseCase playerStatsUseCase;
    private final CompleteGameSessionUseCase completeGameSessionUseCase;

    public GameCompletionConsumer(PlayerStatsUseCase playerStatsUseCase, CompleteGameSessionUseCase completeGameSessionUseCase) {
        this.playerStatsUseCase = playerStatsUseCase;
        this.completeGameSessionUseCase = completeGameSessionUseCase;
    }

    @RabbitListener(queues = RabbitMQConfig.GAME_COMPLETION_QUEUE)
    public void handleGameCompletion(GameCompletionMessage message) {
        log.info("Received full game completion message: {}", message);
        log.info("Received game completion: pythonGameId={}, isDraw={}, winnerId={}",
                message.pythonGameId(), message.isDraw(), message.winnerId());

        try {
            playerStatsUseCase.recordGameCompletion(message);

            UUID winnerId = null;
            if (!message.isDraw() && message.winnerId() != null) {
                winnerId = UUID.fromString(message.winnerId());
            }

            try {
                completeGameSessionUseCase.completeSession(new CompleteGameSessionCommand(
                        UUID.fromString(message.pythonGameId()),
                        winnerId
                ));
                log.info("Successfully completed game session: {}", message.pythonGameId());
            } catch (IllegalArgumentException e) {
                log.warn("Could not complete game session {}: {}. This is expected for AI games not tracked in Java.", message.pythonGameId(), e.getMessage());
            }
            
            log.info("Successfully processed game completion (Stats recorded)");
        } catch (Exception e) {
            log.error("Error processing game completion", e);
            throw e; // RabbitMQ will retry
        }
    }
}