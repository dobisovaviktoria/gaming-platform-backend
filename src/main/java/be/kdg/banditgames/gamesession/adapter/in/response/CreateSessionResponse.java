package be.kdg.banditgames.gamesession.adapter.in.response;

import java.util.List;
import java.util.UUID;

public record CreateSessionResponse(
        UUID sessionId,
        String gameId,
        List<UUID> playerIds
) {}
