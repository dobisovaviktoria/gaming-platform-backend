package be.kdg.banditgames.gamesession.adapter.out.gameSession;

import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GameSessionJpaRepository extends JpaRepository<GameSessionEntity, UUID> {
    Optional<GameSessionEntity> findTopByGameIdAndPlayerIdsContainsAndStatusOrderByStartedAtDesc(
            String gameId,
            UUID playerId,
            GameSessionStatus status
    );
}
