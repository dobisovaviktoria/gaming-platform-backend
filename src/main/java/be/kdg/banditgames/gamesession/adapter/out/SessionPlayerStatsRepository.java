package be.kdg.banditgames.gamesession.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SessionPlayerStatsRepository extends JpaRepository<SessionPlayerStatsEntity, UUID> {
    List<SessionPlayerStatsEntity> findBySessionId(UUID sessionId);
}
