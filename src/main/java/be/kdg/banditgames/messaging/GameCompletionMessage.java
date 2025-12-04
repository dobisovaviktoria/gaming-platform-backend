package be.kdg.banditgames.messaging;// GameCompletionMessage.java

import java.util.Map;

public record GameCompletionMessage(
        String pythonGameId,
        String gameId,
        String playerXId,
        String playerOId,
        String winnerId,
        String loserId,
        boolean isDraw,
        Map<String, Object> winnerStats,
        String completedAt
) {}
