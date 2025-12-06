package be.kdg.banditgames.gamesession.adapter.out.gameSession;

import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsEntity;
import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsJpaRepository;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import be.kdg.banditgames.gamesession.port.out.LoadGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class GameSessionJpaAdapter implements SaveGameSessionPort, LoadGameSessionPort {

    private final GameSessionJpaRepository sessionRepository;
    private final SessionPlayerStatsJpaRepository playerStatsRepository;
    private final GameSessionEntityMapper gameSessionEntityMapper;

    public GameSessionJpaAdapter(GameSessionJpaRepository sessionRepository,
                                 SessionPlayerStatsJpaRepository playerStatsRepository,
                                 GameSessionEntityMapper gameSessionEntityMapper) {
        this.sessionRepository = sessionRepository;
        this.playerStatsRepository = playerStatsRepository;
        this.gameSessionEntityMapper = gameSessionEntityMapper;
    }

    @Override
    public GameSession save(GameSession session) {
        GameSessionEntity entity = gameSessionEntityMapper.toEntity(session);
        GameSessionEntity saved = sessionRepository.save(entity);

        session.playerStats().forEach((playerId, stats) -> {
            SessionPlayerStatsEntity statsEntity = new SessionPlayerStatsEntity(
                    saved.getId(),
                    playerId,
                    stats.score(),
                    stats.kills()
            );
            playerStatsRepository.save(statsEntity);
        });

        return gameSessionEntityMapper.toDomain(saved);
    }

    @Override
    public Optional<GameSession> getById(GameSessionId id) {
        return sessionRepository.findById(id.value()).map(gameSessionEntityMapper::toDomain);
    }

    @Override
    public Optional<GameSession> getInProgressSessionByGameAndPlayer(String gameId, UUID playerId) {
        return sessionRepository.findTopByGameIdAndPlayerIdsContainsAndStatusOrderByStartedAtDesc(
                gameId,
                playerId,
                GameSessionStatus.IN_PROGRESS
        ).map(gameSessionEntityMapper::toDomain);
    }
}
