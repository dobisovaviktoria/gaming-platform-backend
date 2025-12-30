package be.kdg.banditgames.gamesession.domain;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
import be.kdg.banditgames.gamesession.domain.valueobject.SessionPlayerStats;

import java.time.LocalDateTime;
import java.util.*;

public class GameSession {
    private final GameSessionId id;
    private final String gameId;
    private final List<UUID> playerIds;
    private final LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private GameSessionStatus status;
    private final Map<UUID, SessionPlayerStats> playerStats;

    private GameSession(GameSessionId id, String gameId, List<UUID> playerIds,
                        LocalDateTime startedAt, GameSessionStatus status) {
        this.id = id;
        this.gameId = gameId;
        this.playerIds = new ArrayList<>(playerIds);
        this.startedAt = startedAt;
        this.status = status;
        this.playerStats = new HashMap<>();
        playerIds.forEach(playerId -> playerStats.put(playerId, SessionPlayerStats.initial()));
    }

    public static GameSession create(String gameId, List<UUID> playerIds) {
        return new GameSession(
                GameSessionId.generate(),
                gameId,
                playerIds,
                LocalDateTime.now(),
                GameSessionStatus.IN_PROGRESS
        );
    }

    public static GameSession reconstitute(
            GameSessionId id,
            String gameId,
            List<UUID> playerIds,
            LocalDateTime startedAt,
            LocalDateTime endedAt,
            GameSessionStatus status,
            Map<UUID, SessionPlayerStats> stats
    ) {
        GameSession session = new GameSession(id, gameId, playerIds, startedAt, status);
        session.endedAt = endedAt;
        session.playerStats.putAll(stats);
        return session;
    }

    public void recordPlayerAction(UUID playerId, int scoreGained, int killsGained) {
        if (!playerIds.contains(playerId)) {
            throw new IllegalArgumentException("Player not in this session");
        }

        SessionPlayerStats current = playerStats.get(playerId);
        playerStats.put(playerId, current.addScore(scoreGained).addKills(killsGained));
    }

    public GameSessionCompletedEvent complete(UUID winnerId) {
        if (status != GameSessionStatus.IN_PROGRESS) {
            throw new IllegalStateException("Session already completed");
        }

        if (winnerId != null && !playerIds.contains(winnerId)) {
            throw new IllegalArgumentException("Winner " + winnerId + " not in this session. Valid players: " + playerIds);
        }

        this.status = GameSessionStatus.COMPLETED;
        this.endedAt = LocalDateTime.now();

        Map<String, Object> stats = (winnerId != null) ? extractWinnerStats(winnerId) : Collections.emptyMap();

        return new GameSessionCompletedEvent(
                id.value(),
                gameId,
                winnerId,
                stats,
                endedAt
        );
    }

    private Map<String, Object> extractWinnerStats(UUID winnerId) {
        SessionPlayerStats stats = playerStats.get(winnerId);
        return Map.of(
                "score", stats.score(),
                "kills", stats.kills(),
                "isPerfect", stats.score() > 100 && stats.kills() > 5 // example logic
        );
    }

    public GameSessionId id() { return id; }
    public String gameId() { return gameId; }
    public List<UUID> playerIds() { return Collections.unmodifiableList(playerIds); }
    public LocalDateTime startedAt() { return startedAt; }
    public LocalDateTime endedAt() { return endedAt; }
    public GameSessionStatus status() { return status; }
    public Map<UUID, SessionPlayerStats> playerStats() { return Collections.unmodifiableMap(playerStats); }
}