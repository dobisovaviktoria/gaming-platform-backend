package be.kdg.banditgames.gamesession.adapter.out.gameRules;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "game_rules")
public class GameRulesEntity {
    @Id
    private UUID gameId;
    private int maxPlayers;

    public GameRulesEntity() {}

    public UUID getGameId() { return gameId; }
    public int getMaxPlayers() { return maxPlayers; }

    public void setGameId(UUID gameId) {
        this.gameId = gameId;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
}
