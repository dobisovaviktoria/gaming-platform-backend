package be.kdg.banditgames.gamesession.adapter.out.lobby;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lobby_tickets")
public class LobbyTicketEntity {
    @Id
    private UUID id;
    @Column(nullable = false) private UUID gameId;
    @Column(nullable = false) private UUID playerId;
    @Column(nullable = false) private LocalDateTime joinedAt;

    protected LobbyTicketEntity() {}

    public LobbyTicketEntity(UUID id, UUID gameId, UUID playerId, LocalDateTime joinedAt) {
        this.id = id;
        this.gameId = gameId;
        this.playerId = playerId;
        this.joinedAt = joinedAt;
    }

    public UUID getId() { return id; }
    public UUID getGameId() { return gameId; }
    public UUID getPlayerId() { return playerId; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
