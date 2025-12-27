package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;

import java.util.UUID;

public record RespondToInvitationCommand(InvitationId invitationId, UUID responderId, boolean accept) {
    public RespondToInvitationCommand {
        if (invitationId == null) throw new IllegalArgumentException("Invitation ID cannot be null");
        if (responderId == null) throw new IllegalArgumentException("Responder ID cannot be null");
    }
}
