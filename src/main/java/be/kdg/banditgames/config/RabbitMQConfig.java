// RabbitMQConfig.java
package be.kdg.banditgames.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "spring.rabbitmq.enabled", havingValue = "true", matchIfMissing = false)
public class RabbitMQConfig {

    public static final String GAME_COMPLETION_QUEUE = "game.completion.queue";
    public static final String GAME_COMPLETION_EXCHANGE = "game.completion.exchange";
    public static final String GAME_COMPLETION_ROUTING_KEY = "game.completion";

    @Bean
    public Queue gameCompletionQueue() {
        return new Queue(GAME_COMPLETION_QUEUE, true); // durable=true
    }

    @Bean
    public DirectExchange gameCompletionExchange() {
        return new DirectExchange(GAME_COMPLETION_EXCHANGE);
    }

    @Bean
    public Binding gameCompletionBinding(Queue gameCompletionQueue, DirectExchange gameCompletionExchange) {
        return BindingBuilder.bind(gameCompletionQueue)
                .to(gameCompletionExchange)
                .with(GAME_COMPLETION_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}