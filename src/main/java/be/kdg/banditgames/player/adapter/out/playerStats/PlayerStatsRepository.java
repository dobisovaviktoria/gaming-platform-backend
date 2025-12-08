package be.kdg.banditgames.player.adapter.out.playerStats;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlayerStatsRepository extends JpaRepository<PlayerStatsEntity, UUID> {
    Optional<PlayerStatsEntity> findByPlayerIdAndGameId(UUID playerId, String gameId);
}
