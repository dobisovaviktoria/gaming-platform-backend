package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;
import be.kdg.banditgames.gamesession.port.in.RespondToInvitationCommand;
import be.kdg.banditgames.gamesession.port.in.SendInvitationCommand;
import be.kdg.banditgames.gamesession.port.out.LoadGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.LoadGameInvitationPort;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.SaveGameInvitationPort;
import be.kdg.banditgames.gamesession.port.out.player.CheckFriendshipPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GameInvitationUseCaseImplTest {

    private LoadGameInvitationPort loadGameInvitationPort;
    private SaveGameInvitationPort saveGameInvitationPort;
    private CheckFriendshipPort checkFriendshipPort;
    private SaveGameSessionPort saveGameSessionPort;
    private LoadGameSessionPort loadGameSessionPort;
    private GameInvitationUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadGameInvitationPort = mock(LoadGameInvitationPort.class);
        saveGameInvitationPort = mock(SaveGameInvitationPort.class);
        checkFriendshipPort = mock(CheckFriendshipPort.class);
        saveGameSessionPort = mock(SaveGameSessionPort.class);
        loadGameSessionPort = mock(LoadGameSessionPort.class);
        useCase = new GameInvitationUseCaseImpl(loadGameInvitationPort, saveGameInvitationPort, checkFriendshipPort, saveGameSessionPort, loadGameSessionPort);
    }

    @Test
    void sendInvitation_shouldSucceed_whenFriends() {
        UUID inviterId = UUID.randomUUID();
        UUID inviteeId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String url = "localhost:5172";

        SendInvitationCommand command = new SendInvitationCommand(inviterId, inviteeId, gameId, url);

        when(checkFriendshipPort.areFriends(inviterId, inviteeId)).thenReturn(true);
        when(saveGameInvitationPort.save(any(GameInvitation.class))).thenAnswer(i -> i.getArguments()[0]);

        GameInvitation result = useCase.sendInvitation(command);

        assertNotNull(result);
        assertEquals(InvitationStatus.PENDING, result.status());
        verify(saveGameInvitationPort).save(any(GameInvitation.class));
    }

    @Test
    void sendInvitation_shouldFail_whenNotFriends() {
        UUID inviterId = UUID.randomUUID();
        UUID inviteeId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String url = "localhost:5172";

        SendInvitationCommand command = new SendInvitationCommand(inviterId, inviteeId, gameId, url);

        when(checkFriendshipPort.areFriends(inviterId, inviteeId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> useCase.sendInvitation(command));
    }

    @Test
    void respondToInvitation_shouldCreateSession_whenAccepted() {
        UUID inviterId = UUID.randomUUID();
        UUID inviteeId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String url = "localhost:5172";
        GameInvitation invitation = GameInvitation.create(inviterId, inviteeId, gameId, url);

        RespondToInvitationCommand command = new RespondToInvitationCommand(invitation.id(), inviteeId, true);

        when(loadGameInvitationPort.loadById(invitation.id())).thenReturn(Optional.of(invitation));
        when(saveGameInvitationPort.save(any(GameInvitation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(saveGameSessionPort.save(any(GameSession.class))).thenAnswer(i -> {
            GameSession s = (GameSession) i.getArguments()[0];
            return s; // simplified, in reality it might modify ID
        });

        GameSession session = useCase.respondToInvitation(command);

        assertNotNull(session);
        assertEquals(InvitationStatus.ACCEPTED, invitation.status());
        verify(saveGameSessionPort).save(any(GameSession.class));
    }

    @Test
    void respondToInvitation_shouldExpireConflictingInvitations() {
        UUID inviterId = UUID.randomUUID();
        UUID inviteeId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String url = "localhost:5172";

        GameInvitation targetInvitation = GameInvitation.create(inviterId, inviteeId, gameId, url);

        // Another invitation where the inviter is involved (e.g. they invited someone else)
        GameInvitation otherInvitation = GameInvitation.create(inviterId, UUID.randomUUID(), gameId, url);

        when(loadGameInvitationPort.loadById(targetInvitation.id())).thenReturn(Optional.of(targetInvitation));
        // Return other invitation when looking up pending for inviter
        when(loadGameInvitationPort.loadPendingForPlayer(inviterId)).thenReturn(List.of(otherInvitation));
        when(loadGameInvitationPort.loadPendingForPlayer(inviteeId)).thenReturn(List.of());

        RespondToInvitationCommand command = new RespondToInvitationCommand(targetInvitation.id(), inviteeId, true);
        useCase.respondToInvitation(command);

        assertEquals(InvitationStatus.ACCEPTED, targetInvitation.status());
        assertEquals(InvitationStatus.EXPIRED, otherInvitation.status());
        verify(saveGameInvitationPort, times(2)).save(any(GameInvitation.class)); // 1 for target, 1 for other
    }

    @Test
    void getInvitationStatus_shouldReturnSession_whenAccepted() {
        // Arrange
        UUID inviterId = UUID.randomUUID();
        UUID inviteeId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        String url = "localhost:5172";

        GameInvitation invitation = GameInvitation.create(inviterId, inviteeId, gameId, url);
        invitation.accept(); // Manually accept for test

        GameSession session = GameSession.create(gameId.toString(), List.of(inviterId, inviteeId));

        when(loadGameInvitationPort.loadById(invitation.id())).thenReturn(Optional.of(invitation));
        when(loadGameSessionPort.getInProgressSessionByGameAndPlayer(gameId.toString(), inviterId)).thenReturn(Optional.of(session));

        // Act
        var result = useCase.getInvitationStatus(invitation.id());

        // Assert
        assertEquals(InvitationStatus.ACCEPTED, result.invitation().status());
        assertTrue(result.session().isPresent());
        assertEquals(session.id(), result.session().get().id());
    }
}
