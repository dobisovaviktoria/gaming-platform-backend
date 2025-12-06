package be.kdg.banditgames.gamesession.adapter.out.lobby;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface LobbyTicketJpaRepository extends JpaRepository<LobbyTicketEntity, UUID> {
    List<LobbyTicketEntity> findTopNByGameIdAndPlayerIdNotOrderByJoinedAtAsc(UUID gameId, UUID playerId, Pageable pageable);
    Optional<LobbyTicketEntity> findByGameIdAndPlayerId(UUID gameId, UUID playerId);
}
