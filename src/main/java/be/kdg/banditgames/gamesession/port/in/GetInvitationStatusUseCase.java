package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;

import java.util.Optional;

public interface GetInvitationStatusUseCase {
    InvitationStatusResult getInvitationStatus(InvitationId invitationId);

    record InvitationStatusResult(GameInvitation invitation, Optional<GameSession> session) {}
}
