package be.kdg.banditgames.gamesession.adapter.out;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.port.out.GameSessionEventPublisherPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class GameSessionEventPublisher implements GameSessionEventPublisherPort {

    private final ApplicationEventPublisher publisher;

    public GameSessionEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publishSessionCompleted(GameSessionCompletedEvent event) {
        publisher.publishEvent(event);
    }
}
