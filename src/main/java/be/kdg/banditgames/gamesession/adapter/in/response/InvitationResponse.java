package be.kdg.banditgames.gamesession.adapter.in.response;

import java.util.UUID;

public record InvitationResponse(UUID invitationId, UUID inviterId, UUID inviteeId, UUID gameId, String url, String status) {
}
