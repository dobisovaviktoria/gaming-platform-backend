package be.kdg.banditgames.messaging;

import be.kdg.banditgames.config.RabbitMQConfig;
import be.kdg.banditgames.game.port.in.DataGeneratedUseCase;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DataGeneratedConsumer {

    private static final Logger log = LoggerFactory.getLogger(DataGeneratedConsumer.class);

    private final DataGeneratedUseCase dataGeneratedUseCase;

    public DataGeneratedConsumer(DataGeneratedUseCase dataGeneratedUseCase) {
        this.dataGeneratedUseCase = dataGeneratedUseCase;
    }

    @RabbitListener(queues = RabbitMQConfig.DATA_GENERATED_QUEUE)
    public void handleDataGenerated(DataGeneratedMessage message) {
        log.info("Received game completion: path={}, player1={}, player2={}",
                message.path(), message.player1(), message.player1());

        try {
            dataGeneratedUseCase.saveGeneratedData(message);
            log.info("Successfully processed data generation");
        } catch (Exception e) {
            log.error("Error processing data generation", e);
            throw e; // RabbitMQ will retry
        }
    }
}