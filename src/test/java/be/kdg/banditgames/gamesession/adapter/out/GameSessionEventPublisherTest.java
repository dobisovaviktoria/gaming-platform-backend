package be.kdg.banditgames.gamesession.adapter.out;

import be.kdg.banditgames.gamesession.adapter.out.event.GameSessionEventPublisher;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionEventPublisherTest {

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private GameSessionEventPublisher eventPublisher;

    @Test
    void publishSessionCompletedShouldForwardEventToSpring() {
        // Arrange
        GameSessionCompletedEvent event = new GameSessionCompletedEvent(
                UUID.randomUUID(), "game1", UUID.randomUUID(),
                Map.of(), null
        );

        // Act
        eventPublisher.publishSessionCompleted(event);

        // Assert
        verify(publisher).publishEvent(event);
    }
}