package be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "session_player_stats")
public class SessionPlayerStatsEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID sessionId;

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int kills;

    protected SessionPlayerStatsEntity() {}

    public SessionPlayerStatsEntity(UUID sessionId, UUID playerId, int score, int kills) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.score = score;
        this.kills = kills;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getScore() {
        return score;
    }

    public int getKills() {
        return kills;
    }
}