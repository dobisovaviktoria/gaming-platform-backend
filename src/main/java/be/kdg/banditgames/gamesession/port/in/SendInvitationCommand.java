package be.kdg.banditgames.gamesession.port.in;

import java.util.UUID;

public record SendInvitationCommand(UUID inviterId, UUID inviteeId, UUID gameId,  String url) {
    public SendInvitationCommand {
        if (inviterId == null) throw new IllegalArgumentException("Inviter ID cannot be null");
        if (inviteeId == null) throw new IllegalArgumentException("Invitee ID cannot be null");
        if (gameId == null) throw new IllegalArgumentException("Game ID cannot be null");
        if (url == null) throw new IllegalArgumentException("URL cannot be null");
    }
}
