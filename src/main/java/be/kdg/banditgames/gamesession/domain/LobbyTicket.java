package be.kdg.banditgames.gamesession.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class LobbyTicket {
    private final UUID id;
    private final UUID gameId;
    private final UUID playerId;
    private final LocalDateTime joinedAt;

    private LobbyTicket(UUID id, UUID gameId, UUID playerId, LocalDateTime joinedAt) {
        this.id = id;
        this.gameId = gameId;
        this.playerId = playerId;
        this.joinedAt = joinedAt;
    }

    public static LobbyTicket create(UUID gameId, UUID playerId) {
        return new LobbyTicket(
                UUID.randomUUID(),
                gameId,
                playerId,
                LocalDateTime.now()
        );
    }

    public static LobbyTicket reconstitute(UUID id, UUID gameId, UUID playerId, LocalDateTime joinedAt) {
        return new LobbyTicket(id, gameId, playerId, joinedAt);
    }

    public UUID getId() { return id; }
    public UUID getGameId() { return gameId; }
    public UUID getPlayerId() { return playerId; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
