package be.kdg.banditgames.gamesession.adapter.out.gameInvitation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "game_invitations")
public class GameInvitationEntity {
    @Id
    private UUID id;
    @Column(nullable = false) private UUID inviterId;
    @Column(nullable = false) private UUID inviteeId;
    @Column(nullable = false) private UUID gameId;
    @Column(nullable = false) private String url;
    @Column(nullable = false) private String status;
    @Column(nullable = false) private LocalDateTime createdAt;
    private LocalDateTime respondedAt;

    public GameInvitationEntity() {}

    public GameInvitationEntity(UUID id, UUID inviterId, UUID inviteeId, UUID gameId, String url, String status, LocalDateTime createdAt, LocalDateTime respondedAt) {
        this.id = id;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
        this.gameId = gameId;
        this.url = url;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public UUID getId() { return id; }
    public UUID getInviterId() { return inviterId; }
    public UUID getInviteeId() { return inviteeId; }
    public UUID getGameId() { return gameId; }
    public String getUrl() { return url; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
}
