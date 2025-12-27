package be.kdg.banditgames.gamesession.port.in;

import java.util.UUID;

public record SendInvitationCommand(UUID inviterId, UUID inviteeId, UUID gameId) {
    public SendInvitationCommand {
        if (inviterId == null) throw new IllegalArgumentException("Inviter ID cannot be null");
        if (inviteeId == null) throw new IllegalArgumentException("Invitee ID cannot be null");
        if (gameId == null) throw new IllegalArgumentException("Game ID cannot be null");
    }
}
