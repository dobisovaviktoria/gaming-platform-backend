package be.kdg.banditgames.gamesession.adapter.out.event;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.port.out.PublishGameSessionEventPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class GameSessionEventPublisher implements PublishGameSessionEventPort {

    private final ApplicationEventPublisher eventPublisher;

    public GameSessionEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publishSessionCompleted(GameSessionCompletedEvent event) {
        eventPublisher.publishEvent(event);
    }
}
