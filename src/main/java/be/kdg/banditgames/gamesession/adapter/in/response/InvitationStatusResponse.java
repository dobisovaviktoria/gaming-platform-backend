package be.kdg.banditgames.gamesession.adapter.in.response;

import java.util.UUID;

public record InvitationStatusResponse(
        UUID invitationId,
        String status,
        UUID sessionId
) {}
