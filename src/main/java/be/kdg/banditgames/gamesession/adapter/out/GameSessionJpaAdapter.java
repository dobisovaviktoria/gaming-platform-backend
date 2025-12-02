package be.kdg.banditgames.gamesession.adapter.out;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.SessionPlayerStats;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class GameSessionJpaAdapter implements GameSessionRepositoryPort {

    private final GameSessionRepository sessionRepo;
    private final SessionPlayerStatsRepository statsRepo;

    public GameSessionJpaAdapter(GameSessionRepository sessionRepo,
                                 SessionPlayerStatsRepository statsRepo) {
        this.sessionRepo = sessionRepo;
        this.statsRepo = statsRepo;
    }

    @Override
    public GameSession save(GameSession session) {
        GameSessionEntity entity = toEntity(session);
        GameSessionEntity saved = sessionRepo.save(entity);

        // Save player stats
        session.getPlayerStats().forEach((playerId, stats) -> {
            SessionPlayerStatsEntity statsEntity = new SessionPlayerStatsEntity(
                    saved.getId(),
                    playerId,
                    stats.score(),
                    stats.kills()
            );
            statsRepo.save(statsEntity);
        });

        return toDomain(saved);
    }

    @Override
    public Optional<GameSession> findById(GameSessionId id) {
        return sessionRepo.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<GameSession> findInProgressSessionByGameAndPlayer(String gameId, UUID playerId) {
        return sessionRepo.findTopByGameIdAndPlayerIdsContainsAndStatusOrderByStartedAtDesc(
                gameId,
                playerId,
                GameSessionStatus.IN_PROGRESS
        ).map(this::toDomain);
    }

    private GameSession toDomain(GameSessionEntity entity) {
        Map<UUID, SessionPlayerStats> stats = new HashMap<>();
        statsRepo.findBySessionId(entity.getId()).forEach(statEntity ->
                stats.put(statEntity.getPlayerId(),
                        new SessionPlayerStats(statEntity.getScore(), statEntity.getKills()))
        );

        return GameSession.reconstitute(
                GameSessionId.from(entity.getId()),
                entity.getGameId(),
                entity.getPlayerIds(),
                entity.getStartedAt(),
                entity.getEndedAt(),
                entity.getStatus(),
                stats
        );
    }

    private GameSessionEntity toEntity(GameSession session) {
        GameSessionEntity entity = new GameSessionEntity();
        entity.setId(session.getId().value());
        entity.setGameId(session.getGameId());
        entity.setPlayerIds(session.getPlayerIds());
        entity.setStartedAt(session.getStartedAt());
        entity.setEndedAt(session.getEndedAt());
        entity.setStatus(session.getStatus());
        return entity;
    }
}
