package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.GameInvitation;

public interface SendInvitationUseCase {
    GameInvitation sendInvitation(SendInvitationCommand command);
}
