package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.GameSession;

public interface RespondToInvitationUseCase {
    // Returns GameSession if accepted and started, null if rejected
    GameSession respondToInvitation(RespondToInvitationCommand command);
}
