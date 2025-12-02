package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.valueobject.JoinLobbyResult;

import java.util.UUID;

public interface LobbyUseCase {
    JoinLobbyResult joinLobby(UUID gameId, UUID playerId);
    JoinLobbyResult checkLobbyStatus(UUID gameId, UUID playerId);
}
