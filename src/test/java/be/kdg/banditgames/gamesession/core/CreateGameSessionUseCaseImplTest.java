package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.port.in.CreateGameSessionCommand;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateGameSessionUseCaseImplTest {

    @Mock
    private SaveGameSessionPort saveGameSessionPort;

    @InjectMocks
    private CreateGameSessionUseCaseImpl sut;

    @Test
    void shouldCreateGameSession() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        CreateGameSessionCommand command = new CreateGameSessionCommand(gameId, playerIds);

        GameSession expectedSession = GameSession.create(gameId, playerIds);
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(expectedSession);

        //Act
        GameSession result = sut.createSession(command);

        //Assert
        assertNotNull(result);
        assertEquals(gameId, result.gameId());
        assertEquals(2, result.playerIds().size());
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
    }

    @Test
    void shouldCallSavePortExactlyOnce() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        CreateGameSessionCommand command = new CreateGameSessionCommand(gameId, playerIds);

        GameSession session = GameSession.create(gameId, playerIds);
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);

        //Act
        sut.createSession(command);

        //Assert
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
    }

    @Test
    void shouldCreateSessionWithMultiplePlayers() {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        CreateGameSessionCommand command = new CreateGameSessionCommand(gameId, playerIds);

        GameSession expectedSession = GameSession.create(gameId, playerIds);
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(expectedSession);

        //Act
        GameSession result = sut.createSession(command);

        //Assert
        assertEquals(4, result.playerIds().size());
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
    }
}
