package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.port.out.GameSessionEventPublisherPort;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {

    @Mock
    private GameSessionRepositoryPort sessionRepo;

    @Mock
    private GameSessionEventPublisherPort eventPublisher;

    @InjectMocks
    private GameSessionService gameSessionService;

    @Test
    void completeSessionShouldCompleteSessionAndPublishEvent() {
        // Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        UUID loserId = UUID.randomUUID();
        String gameId = "game-123";

        GameSession session = GameSession.create(gameId, Arrays.asList(winnerId, loserId));
        session.recordPlayerAction(winnerId, 150, 10);

        when(sessionRepo.findById(GameSessionId.from(sessionId)))
                .thenReturn(Optional.of(session));
        when(sessionRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        gameSessionService.completeSession(sessionId, winnerId);

        // Assert
        ArgumentCaptor<GameSession> sessionCaptor = ArgumentCaptor.forClass(GameSession.class);
        verify(sessionRepo).save(sessionCaptor.capture());

        GameSession savedSession = sessionCaptor.getValue();
        assertThat(savedSession.getStatus().name()).isEqualTo("COMPLETED");
        assertThat(savedSession.getEndedAt()).isNotNull();

        ArgumentCaptor<GameSessionCompletedEvent> eventCaptor =
                ArgumentCaptor.forClass(GameSessionCompletedEvent.class);
        verify(eventPublisher).publishSessionCompleted(eventCaptor.capture());

        GameSessionCompletedEvent event = eventCaptor.getValue();
        assertThat(event.winnerId()).isEqualTo(winnerId);
        assertThat(event.gameId()).isEqualTo(gameId);
    }

    @Test
    void completeSessionShouldThrowExceptionWhenSessionNotFound() {
        // Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();

        when(sessionRepo.findById(GameSessionId.from(sessionId)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> gameSessionService.completeSession(sessionId, winnerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Session not found");

        verify(eventPublisher, never()).publishSessionCompleted(any());
    }
}