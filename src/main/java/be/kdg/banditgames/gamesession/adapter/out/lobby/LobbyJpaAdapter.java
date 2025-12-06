package be.kdg.banditgames.gamesession.adapter.out.lobby;

import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import be.kdg.banditgames.gamesession.port.out.DeleteLobbyPort;
import be.kdg.banditgames.gamesession.port.out.LoadLobbyPort;
import be.kdg.banditgames.gamesession.port.out.SaveLobbyPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class LobbyJpaAdapter implements LoadLobbyPort, SaveLobbyPort, DeleteLobbyPort {

    private final LobbyTicketJpaRepository repository;
    private final LobbyEntityMapper mapper;

    public LobbyJpaAdapter(LobbyTicketJpaRepository repository,  LobbyEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public LobbyTicket save(LobbyTicket ticket) {
        LobbyTicketEntity entity = mapper.toEntity(ticket);
        LobbyTicketEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<LobbyTicket> getByGameAndPlayer(UUID gameId, UUID playerId) {
        return repository.findByGameIdAndPlayerId(gameId, playerId).map(mapper::toDomain);
    }

    @Override
    public List<LobbyTicket> getOldestByGameExcludingPlayer(UUID gameId, UUID excludePlayerId, int limit) {
        return repository.findTopNByGameIdAndPlayerIdNotOrderByJoinedAtAsc(
                        gameId,
                        excludePlayerId,
                        PageRequest.of(0, limit)
                ).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID ticketId) {
        repository.deleteById(ticketId);
    }

    @Override
    public void deleteAll() {
        repository.deleteAllInBatch();
    }
}
