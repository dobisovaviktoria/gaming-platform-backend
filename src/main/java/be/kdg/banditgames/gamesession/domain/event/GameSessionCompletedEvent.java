package be.kdg.banditgames.gamesession.domain.event;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record GameSessionCompletedEvent(
        UUID sessionId,
        String gameId,
        UUID winnerId,
        Map<String, Object> winnerStats,
        LocalDateTime completedAt
) {}
