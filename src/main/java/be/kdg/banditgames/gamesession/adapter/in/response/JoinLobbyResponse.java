package be.kdg.banditgames.gamesession.adapter.in.response;

public record JoinLobbyResponse(
        String status,
        String sessionId, // null if waiting
        String message
) {}
