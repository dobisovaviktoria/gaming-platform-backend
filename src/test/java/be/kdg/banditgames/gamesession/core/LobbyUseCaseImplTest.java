package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.adapter.in.response.JoinLobbyResponse;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import be.kdg.banditgames.gamesession.domain.valueobject.GameRules;
import be.kdg.banditgames.gamesession.domain.valueobject.LobbyStatus;
import be.kdg.banditgames.gamesession.port.in.CheckLobbyStatusCommand;
import be.kdg.banditgames.gamesession.port.in.JoinLobbyCommand;
import be.kdg.banditgames.gamesession.port.out.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LobbyUseCaseImplTest {

    @Mock
    private LoadGameRulesPort loadGameRulesPort;

    @Mock
    private LoadLobbyPort loadLobbyPort;

    @Mock
    private LoadGameSessionPort loadGameSessionPort;

    @Mock
    private SaveGameSessionPort saveGameSessionPort;

    @Mock
    private SaveLobbyPort saveLobbyPort;

    @Mock
    private DeleteLobbyPort deleteLobbyPort;

    @InjectMocks
    private LobbyUseCaseImpl sut;

    @Test
    void shouldAddPlayerToLobbyWhenNotEnoughOpponents() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        JoinLobbyCommand command = new JoinLobbyCommand(gameId, playerId);

        GameRules rules = new GameRules(gameId, 4);
        when(loadGameRulesPort.getByGameId(gameId)).thenReturn(Optional.of(rules));
        when(loadLobbyPort.getOldestByGameExcludingPlayer(eq(gameId), eq(playerId), eq(3)))
                .thenReturn(List.of());
        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.empty());

        //Act
        JoinLobbyResponse response = sut.joinLobby(command);

        //Assert
        assertEquals(LobbyStatus.WAITING.toString(), response.status());
        assertNull(response.sessionId());
        verify(saveLobbyPort, times(1)).save(any(LobbyTicket.class));
        verify(saveGameSessionPort, never()).save(any(GameSession.class));
    }

    @Test
    void shouldMatchPlayersWhenEnoughOpponentsFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID opponent1 = UUID.randomUUID();
        UUID opponent2 = UUID.randomUUID();
        JoinLobbyCommand command = new JoinLobbyCommand(gameId, playerId);

        GameRules rules = new GameRules(gameId, 3);
        LobbyTicket ticket1 = LobbyTicket.create(gameId, opponent1);
        LobbyTicket ticket2 = LobbyTicket.create(gameId, opponent2);
        GameSession session = GameSession.create(gameId.toString(), List.of(playerId, opponent1, opponent2));

        when(loadGameRulesPort.getByGameId(gameId)).thenReturn(Optional.of(rules));
        when(loadLobbyPort.getOldestByGameExcludingPlayer(eq(gameId), eq(playerId), eq(2)))
                .thenReturn(List.of(ticket1, ticket2));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);
        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.empty());

        //Act
        JoinLobbyResponse response = sut.joinLobby(command);

        //Assert
        assertEquals(LobbyStatus.MATCHED.toString(), response.status());
        assertNotNull(response.sessionId());
        verify(saveGameSessionPort, times(1)).save(any(GameSession.class));
        verify(deleteLobbyPort, times(2)).deleteById(any(UUID.class));
    }

    @Test
    void shouldNotAddPlayerTwiceToLobby() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        JoinLobbyCommand command = new JoinLobbyCommand(gameId, playerId);

        GameRules rules = new GameRules(gameId, 4);
        LobbyTicket existingTicket = LobbyTicket.create(gameId, playerId);

        when(loadGameRulesPort.getByGameId(gameId)).thenReturn(Optional.of(rules));
        when(loadLobbyPort.getOldestByGameExcludingPlayer(eq(gameId), eq(playerId), eq(3)))
                .thenReturn(List.of());
        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.of(existingTicket));

        //Act
        JoinLobbyResponse response = sut.joinLobby(command);

        //Assert
        assertEquals(LobbyStatus.WAITING.toString(), response.status());
        verify(saveLobbyPort, never()).save(any(LobbyTicket.class));
    }

    @Test
    void shouldThrowExceptionWhenGameRulesNotFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        JoinLobbyCommand command = new JoinLobbyCommand(gameId, playerId);

        when(loadGameRulesPort.getByGameId(gameId)).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.joinLobby(command));
        verify(saveLobbyPort, never()).save(any(LobbyTicket.class));
    }

    @Test
    void shouldCheckLobbyStatusWhenPlayerStillWaiting() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        CheckLobbyStatusCommand command = new CheckLobbyStatusCommand(gameId, playerId);

        LobbyTicket ticket = LobbyTicket.create(gameId, playerId);
        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.of(ticket));

        //Act
        JoinLobbyResponse response = sut.checkLobby(command);

        //Assert
        assertEquals(LobbyStatus.WAITING.toString(), response.status());
        assertNull(response.sessionId());
    }

    @Test
    void shouldCheckLobbyStatusWhenPlayerMatched() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        CheckLobbyStatusCommand command = new CheckLobbyStatusCommand(gameId, playerId);

        GameSession session = GameSession.create(gameId.toString(), List.of(playerId, UUID.randomUUID()));

        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.empty());
        when(loadGameSessionPort.getInProgressSessionByGameAndPlayer(gameId.toString(), playerId))
                .thenReturn(Optional.of(session));

        //Act
        JoinLobbyResponse response = sut.checkLobby(command);

        //Assert
        assertEquals(LobbyStatus.MATCHED.toString(), response.status());
        assertNotNull(response.sessionId());
    }

    @Test
    void shouldReturnWaitingWhenNoTicketAndNoSession() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        CheckLobbyStatusCommand command = new CheckLobbyStatusCommand(gameId, playerId);

        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.empty());
        when(loadGameSessionPort.getInProgressSessionByGameAndPlayer(gameId.toString(), playerId))
                .thenReturn(Optional.empty());

        //Act
        JoinLobbyResponse response = sut.checkLobby(command);

        //Assert
        assertEquals(LobbyStatus.WAITING.toString(), response.status());
        assertNull(response.sessionId());
    }

    @Test
    void shouldDeleteOpponentTicketsWhenMatched() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID opponent = UUID.randomUUID();
        JoinLobbyCommand command = new JoinLobbyCommand(gameId, playerId);

        GameRules rules = new GameRules(gameId, 2);
        LobbyTicket opponentTicket = LobbyTicket.create(gameId, opponent);
        GameSession session = GameSession.create(gameId.toString(), List.of(playerId, opponent));

        when(loadGameRulesPort.getByGameId(gameId)).thenReturn(Optional.of(rules));
        when(loadLobbyPort.getOldestByGameExcludingPlayer(eq(gameId), eq(playerId), eq(1)))
                .thenReturn(List.of(opponentTicket));
        when(saveGameSessionPort.save(any(GameSession.class))).thenReturn(session);
        when(loadLobbyPort.getByGameAndPlayer(gameId, playerId)).thenReturn(Optional.empty());

        //Act
        sut.joinLobby(command);

        //Assert
        verify(deleteLobbyPort, times(1)).deleteById(opponentTicket.id());
    }
}