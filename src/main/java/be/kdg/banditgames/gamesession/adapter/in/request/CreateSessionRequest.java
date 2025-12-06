package be.kdg.banditgames.gamesession.adapter.in.request;

import java.util.List;
import java.util.UUID;

public record CreateSessionRequest(
        String gameId,
        List<UUID> playerIds
) {}
