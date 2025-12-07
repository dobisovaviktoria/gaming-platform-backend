package be.kdg.banditgames.gamesession.adapter.out.lobby;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LobbyTicketJpaRepository extends JpaRepository<LobbyTicketEntity, UUID> {
    List<LobbyTicketEntity> findByGameIdAndPlayerIdNotOrderByJoinedAtAsc(UUID gameId, UUID playerId, Pageable pageable);
    Optional<LobbyTicketEntity> findByGameIdAndPlayerId(UUID gameId, UUID playerId);
}
