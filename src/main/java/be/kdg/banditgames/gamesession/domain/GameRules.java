package be.kdg.banditgames.gamesession.domain;

import java.util.UUID;

public class GameRules {
    private final UUID gameId;
    private final int maxPlayers;

    private GameRules(UUID gameId, int maxPlayers) {
        this.gameId = gameId;
        this.maxPlayers = maxPlayers;
    }

    public static GameRules reconstitute(UUID gameId, int maxPlayers) {
        return new GameRules(gameId, maxPlayers);
    }

    public UUID getGameId() { return gameId; }
    public int getMaxPlayers() { return maxPlayers; }
}
