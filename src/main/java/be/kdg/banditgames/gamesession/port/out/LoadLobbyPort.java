package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.LobbyTicket;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadLobbyPort {
    Optional<LobbyTicket> getByGameAndPlayer(UUID gameId, UUID playerId);
    List<LobbyTicket> getOldestByGameExcludingPlayer(UUID gameId, UUID excludePlayerId, int limit);
}
