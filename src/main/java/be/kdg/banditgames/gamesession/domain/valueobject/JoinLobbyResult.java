package be.kdg.banditgames.gamesession.domain.valueobject;

import java.util.UUID;

public record JoinLobbyResult(
        LobbyStatus status,
        UUID sessionId,
        String message
) {}
