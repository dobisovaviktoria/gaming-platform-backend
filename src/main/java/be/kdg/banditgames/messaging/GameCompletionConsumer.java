package be.kdg.banditgames.messaging;


import be.kdg.banditgames.config.RabbitMQConfig;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameCompletionConsumer {

    private static final Logger log = LoggerFactory.getLogger(GameCompletionConsumer.class);

    private final PlayerStatsUseCase playerStatsUseCase;

    public GameCompletionConsumer(PlayerStatsUseCase playerStatsUseCase) {
        this.playerStatsUseCase = playerStatsUseCase;
    }

    @RabbitListener(queues = RabbitMQConfig.GAME_COMPLETION_QUEUE)
    public void handleGameCompletion(GameCompletionMessage message) {
        log.info("Received game completion: pythonGameId={}, isDraw={}, winnerId={}",
                message.pythonGameId(), message.isDraw(), message.winnerId());

        try {
            playerStatsUseCase.recordGameCompletion(message);
            log.info("Successfully processed game completion");
        } catch (Exception e) {
            log.error("Error processing game completion", e);
            throw e; // RabbitMQ will retry
        }
    }
}