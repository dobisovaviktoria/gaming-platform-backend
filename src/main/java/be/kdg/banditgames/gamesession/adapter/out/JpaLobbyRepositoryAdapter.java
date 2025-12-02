package be.kdg.banditgames.gamesession.adapter.out;


import be.kdg.banditgames.gamesession.domain.GameRules;
import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import be.kdg.banditgames.gamesession.port.out.GameRulesRepositoryPort;
import be.kdg.banditgames.gamesession.port.out.LobbyRepositoryPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JpaLobbyRepositoryAdapter implements LobbyRepositoryPort, GameRulesRepositoryPort {

    private final LobbyTicketJpaRepository lobbyRepo;
    private final GameRulesJpaRepository rulesRepo;

    public JpaLobbyRepositoryAdapter(LobbyTicketJpaRepository lobbyRepo, GameRulesJpaRepository rulesRepo) {
        this.lobbyRepo = lobbyRepo;
        this.rulesRepo = rulesRepo;
    }

    @Override
    public Optional<GameRules> findByGameId(UUID gameId) {
        return rulesRepo.findById(gameId)
                .map(e -> GameRules.reconstitute(e.getGameId(), e.getMaxPlayers()));
    }

    @Override
    public void save(LobbyTicket ticket) {
        LobbyTicketEntity entity = new LobbyTicketEntity(
                ticket.getId(),
                ticket.getGameId(),
                ticket.getPlayerId(),
                ticket.getJoinedAt()
        );
        lobbyRepo.save(entity);
    }

    @Override
    public void deleteAllTickets(UUID ticketId) {
        lobbyRepo.deleteById(ticketId);
    }

    @Override
    public void deleteAllTickets() {
        lobbyRepo.deleteAllInBatch();
    }

    @Override
    public List<LobbyTicket> findOldestTickets(UUID gameId, UUID excludingPlayerId, int limit) {
        return lobbyRepo.findTopNByGameIdAndPlayerIdNotOrderByJoinedAtAsc(
                        gameId,
                        excludingPlayerId,
                        PageRequest.of(0, limit)
                ).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<LobbyTicket> findByGameIdAndPlayerId(UUID gameId, UUID playerId) {
        return lobbyRepo.findByGameIdAndPlayerId(gameId, playerId)
                .map(this::toDomain);
    }

    private LobbyTicket toDomain(LobbyTicketEntity e) {
        return LobbyTicket.reconstitute(e.getId(), e.getGameId(), e.getPlayerId(), e.getJoinedAt());
    }
}
