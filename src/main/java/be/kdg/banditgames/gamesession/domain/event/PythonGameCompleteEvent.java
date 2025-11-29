package be.kdg.banditgames.gamesession.domain.event;

import java.util.Map;
import java.util.UUID;

public record PythonGameCompleteEvent(
        String pythonGameId,
        String gameId,
        UUID playerXId,
        UUID playerOId,
        UUID winnerId,
        Map<String, Object> winnerStats,
        String completedAt
) {}