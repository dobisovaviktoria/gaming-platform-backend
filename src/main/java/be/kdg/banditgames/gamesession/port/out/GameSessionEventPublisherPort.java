package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;

public interface GameSessionEventPublisherPort {
    void publishSessionCompleted(GameSessionCompletedEvent event);
}
