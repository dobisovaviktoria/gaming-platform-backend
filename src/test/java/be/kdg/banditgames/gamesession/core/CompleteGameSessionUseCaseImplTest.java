package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionCommand;
import be.kdg.banditgames.gamesession.port.out.LoadGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.PublishGameSessionEventPort;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompleteGameSessionUseCaseImplTest {

    @Mock
    private LoadGameSessionPort loadGameSessionPort;

    @Mock
    private SaveGameSessionPort saveGameSessionPort;

    @Mock
    private PublishGameSessionEventPort publishGameSessionEventPort;

    @InjectMocks
    private CompleteGameSessionUseCaseImpl sut;

    @Test
    void shouldCompleteSession() {
        //Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());

        GameSession session = GameSession.create(gameId, playerIds);
        when(loadGameSessionPort.getById(any(GameSessionId.class))).thenReturn(Optional.of(session));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);

        CompleteGameSessionCommand command = new CompleteGameSessionCommand(sessionId, winnerId);

        //Act
        sut.completeSession(command);

        //Assert
        verify(loadGameSessionPort, times(1)).getById(any(GameSessionId.class));
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
        verify(publishGameSessionEventPort, times(1)).publishSessionCompleted(any(GameSessionCompletedEvent.class));
    }

    @Test
    void shouldPublishEventWithCorrectData() {
        //Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());

        GameSession session = GameSession.create(gameId, playerIds);
        session.recordPlayerAction(winnerId, 150, 10);

        when(loadGameSessionPort.getById(any(GameSessionId.class))).thenReturn(Optional.of(session));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);

        CompleteGameSessionCommand command = new CompleteGameSessionCommand(sessionId, winnerId);
        ArgumentCaptor<GameSessionCompletedEvent> eventCaptor = ArgumentCaptor.forClass(GameSessionCompletedEvent.class);

        //Act
        sut.completeSession(command);

        //Assert
        verify(publishGameSessionEventPort).publishSessionCompleted(eventCaptor.capture());
        GameSessionCompletedEvent capturedEvent = eventCaptor.getValue();
        assertEquals(winnerId, capturedEvent.winnerId());
        assertEquals(gameId, capturedEvent.gameId());
        assertNotNull(capturedEvent.winnerStats());
    }

    @Test
    void shouldThrowExceptionWhenSessionNotFound() {
        //Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        when(loadGameSessionPort.getById(any(GameSessionId.class))).thenReturn(Optional.empty());

        CompleteGameSessionCommand command = new CompleteGameSessionCommand(sessionId, winnerId);

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.completeSession(command));
        verify(saveGameSessionPort, never()).save(any(GameSession.class));
        verify(publishGameSessionEventPort, never()).publishSessionCompleted(any(GameSessionCompletedEvent.class));
    }

    @Test
    void shouldSaveSessionBeforePublishingEvent() {
        //Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(winnerId, UUID.randomUUID());

        GameSession session = GameSession.create(gameId, playerIds);
        when(loadGameSessionPort.getById(any(GameSessionId.class))).thenReturn(Optional.of(session));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);

        CompleteGameSessionCommand command = new CompleteGameSessionCommand(sessionId, winnerId);

        //Act
        sut.completeSession(command);

        //Assert
        var inOrder = inOrder(saveGameSessionPort, publishGameSessionEventPort);
        inOrder.verify(saveGameSessionPort).save(any(GameSession.class));
        inOrder.verify(publishGameSessionEventPort).publishSessionCompleted(any(GameSessionCompletedEvent.class));
    }

    @Test
    void shouldCompleteSessionAsDraw() {
        //Arrange
        UUID sessionId = UUID.randomUUID();
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());

        GameSession session = GameSession.create(gameId, playerIds);
        when(loadGameSessionPort.getById(any(GameSessionId.class))).thenReturn(Optional.of(session));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);

        CompleteGameSessionCommand command = new CompleteGameSessionCommand(sessionId, null);

        //Act
        sut.completeSession(command);

        //Assert
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
        ArgumentCaptor<GameSessionCompletedEvent> eventCaptor = ArgumentCaptor.forClass(GameSessionCompletedEvent.class);
        verify(publishGameSessionEventPort).publishSessionCompleted(eventCaptor.capture());
        assertNull(eventCaptor.getValue().winnerId());
    }
}
