package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.LobbyTicket;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LobbyRepositoryPort {
    void save(LobbyTicket ticket);
    void deleteAllTickets(UUID ticketId);
    void deleteAllTickets();
    List<LobbyTicket> findOldestTickets(UUID gameId, UUID excludingPlayerId, int limit);
    Optional<LobbyTicket> findByGameIdAndPlayerId(UUID gameId, UUID playerId);
}
