package be.kdg.banditgames.gamesession.adapter.out.gameSession;

import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsJpaRepository;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.SessionPlayerStats;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GameSessionEntityMapper {

    private final SessionPlayerStatsJpaRepository playerStatsRepository;

    public GameSessionEntityMapper(SessionPlayerStatsJpaRepository playerStatsRepository) {
        this.playerStatsRepository = playerStatsRepository;
    }

    public GameSession toDomain(GameSessionEntity entity) {

        Map<UUID, SessionPlayerStats> stats = new HashMap<>();
        playerStatsRepository.findBySessionId(entity.getId())
                .forEach(statEntity -> stats.put(
                        statEntity.getPlayerId(),
                        new SessionPlayerStats(statEntity.getScore(), statEntity.getKills())
                ));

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

    public GameSessionEntity toEntity(GameSession session) {
        GameSessionEntity entity = new GameSessionEntity();
        entity.setId(session.id().value());
        entity.setGameId(session.gameId());
        entity.setPlayerIds(session.playerIds());
        entity.setStartedAt(session.startedAt());
        entity.setEndedAt(session.endedAt());
        entity.setStatus(session.status());
        return entity;
    }
}
