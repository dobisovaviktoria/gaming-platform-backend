package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;
import be.kdg.banditgames.gamesession.port.in.*;
import be.kdg.banditgames.gamesession.port.out.LoadGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.LoadGameInvitationPort;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.SaveGameInvitationPort;
import be.kdg.banditgames.gamesession.port.out.player.CheckFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class GameInvitationUseCaseImpl implements SendInvitationUseCase, RespondToInvitationUseCase, GetPendingInvitationsUseCase, GetInvitationStatusUseCase {

    private final LoadGameInvitationPort loadGameInvitationPort;
    private final SaveGameInvitationPort saveGameInvitationPort;
    private final CheckFriendshipPort checkFriendshipPort;
    private final SaveGameSessionPort saveGameSessionPort;
    private final LoadGameSessionPort loadGameSessionPort;

    public GameInvitationUseCaseImpl(LoadGameInvitationPort loadGameInvitationPort,
                                     SaveGameInvitationPort saveGameInvitationPort,
                                     CheckFriendshipPort checkFriendshipPort,
                                     SaveGameSessionPort saveGameSessionPort,
                                     LoadGameSessionPort loadGameSessionPort) {
        this.loadGameInvitationPort = loadGameInvitationPort;
        this.saveGameInvitationPort = saveGameInvitationPort;
        this.checkFriendshipPort = checkFriendshipPort;
        this.saveGameSessionPort = saveGameSessionPort;
        this.loadGameSessionPort = loadGameSessionPort;
    }

    @Override
    public GameInvitation sendInvitation(SendInvitationCommand command) {
        if (!checkFriendshipPort.areFriends(command.inviterId(), command.inviteeId())) {
            throw new IllegalArgumentException("Players are not friends");
        }

        GameInvitation invitation = GameInvitation.create(
                command.inviterId(),
                command.inviteeId(),
                command.gameId(),
                command.url()
        );

        return saveGameInvitationPort.save(invitation);
    }

    @Override
    public GameSession respondToInvitation(RespondToInvitationCommand command) {
        GameInvitation invitation = loadGameInvitationPort.loadById(command.invitationId())
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found: " + command.invitationId()));

        if (!invitation.inviteeId().equals(command.responderId())) {
            throw new IllegalArgumentException("Only the invitee can respond to this invitation");
        }

        if (command.accept()) {
            invitation.accept();
            saveGameInvitationPort.save(invitation);

            // Expire other pending invitations for both players to prevent concurrent session creation
            expireOtherInvitations(invitation.inviterId());
            expireOtherInvitations(invitation.inviteeId());

            // Create Game Session
            GameSession session = GameSession.create(
                    invitation.gameId().toString(),
                    List.of(invitation.inviterId(), invitation.inviteeId())
            );
            return saveGameSessionPort.save(session);
        } else {
            invitation.reject();
            saveGameInvitationPort.save(invitation);
            return null;
        }
    }

    @Override
    public List<GameInvitation> getPendingInvitations(UUID playerId) {
        return loadGameInvitationPort.loadPendingByInvitee(playerId);
    }

    @Override
    public InvitationStatusResult getInvitationStatus(be.kdg.banditgames.gamesession.domain.valueobject.InvitationId invitationId) {
        GameInvitation invitation = loadGameInvitationPort.loadById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found: " + invitationId));

        Optional<GameSession> session = Optional.empty();
        if (invitation.status() == InvitationStatus.ACCEPTED) {
            // Find session for inviter and game
            session = loadGameSessionPort.getInProgressSessionByGameAndPlayer(invitation.gameId().toString(), invitation.inviterId())
                    .filter(s -> s.playerIds().contains(invitation.inviteeId())); // Verify invitee is also in it
        }

        return new InvitationStatusResult(invitation, session);
    }

    private void expireOtherInvitations(java.util.UUID playerId) {
        List<GameInvitation> pendingInvitations = loadGameInvitationPort.loadPendingForPlayer(playerId);
        for (GameInvitation pending : pendingInvitations) {
            // We only expire PENDING invitations that are NOT the one we just accepted (though the status check handles it mostly)
            if (pending.status() == InvitationStatus.PENDING) {
                pending.expire();
                saveGameInvitationPort.save(pending);
            }
        }
    }
}
