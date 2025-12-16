package be.kdg.banditgames.config;

import be.kdg.banditgames.chessacl.dto.AchievementAcquiredMessage;
import be.kdg.banditgames.chessacl.dto.ExternalGameEndedEvent;
import be.kdg.banditgames.chessacl.dto.GameRegisteredMessage;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConditionalOnProperty(name = "spring.rabbitmq.enabled", havingValue = "true", matchIfMissing = false)
public class ChessRabbitMQConfig {

    public static final String CHESS_EVENTS_QUEUE = "chess.events.queue";
    public static final String GAME_EXCHANGE = "gameExchange";
    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    public static final String ACHIEVEMENT_ACQUIRED_ROUTING_KEY = "achievement.acquired";
    public static final String GAME_ENDED_ROUTING_KEY = "game.ended";

    @Bean
    public Queue chessEventsQueue() {
        return new Queue(CHESS_EVENTS_QUEUE, true);
    }

    @Bean
    public TopicExchange gameExchange() {
        return new TopicExchange(GAME_EXCHANGE);
    }

    @Bean
    public Binding gameRegisteredBinding(Queue chessEventsQueue, TopicExchange gameExchange) {
        return BindingBuilder.bind(chessEventsQueue)
                .to(gameExchange)
                .with(GAME_REGISTERED_ROUTING_KEY);
    }

    @Bean
    public Binding achievementAcquiredBinding(Queue chessEventsQueue, TopicExchange gameExchange) {
        return BindingBuilder.bind(chessEventsQueue)
                .to(gameExchange)
                .with(ACHIEVEMENT_ACQUIRED_ROUTING_KEY);
    }

    @Bean
    public Binding gameEndedBinding(Queue chessEventsQueue, TopicExchange gameExchange) {
        return BindingBuilder.bind(chessEventsQueue)
                .to(gameExchange)
                .with(GAME_ENDED_ROUTING_KEY);
    }

    @Bean
    public DefaultClassMapper classMapper() {
        DefaultClassMapper classMapper = new DefaultClassMapper();
        Map<String, Class<?>> idClassMapping = new HashMap<>();
        idClassMapping.put("GAME_REGISTERED", GameRegisteredMessage.class);
        idClassMapping.put("GAME_ENDED", ExternalGameEndedEvent.class);
        idClassMapping.put("ACHIEVEMENT_ACQUIRED", AchievementAcquiredMessage.class);
        classMapper.setIdClassMapping(idClassMapping);
        return classMapper;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            Jackson2JsonMessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        messageConverter.setClassMapper(classMapper());
        factory.setMessageConverter(messageConverter);
        return factory;
    }
}
