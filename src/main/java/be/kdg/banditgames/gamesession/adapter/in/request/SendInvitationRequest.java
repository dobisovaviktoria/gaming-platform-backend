package be.kdg.banditgames.gamesession.adapter.in.request;

import java.util.UUID;

public record SendInvitationRequest(UUID inviteeId, UUID gameId, String url) {
}
