package be.kdg.banditgames.gamesession.domain;

import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class GameInvitation {
    private final InvitationId id;
    private final UUID inviterId;
    private final UUID inviteeId;
    private final UUID gameId;
    private final String url;
    private InvitationStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime respondedAt;

    // Default expiration time in minutes
    private static final int EXPIRATION_MINUTES = 15;

    private GameInvitation(InvitationId id, UUID inviterId, UUID inviteeId, UUID gameId, String url,
                           InvitationStatus status, LocalDateTime createdAt, LocalDateTime respondedAt) {
        this.id = id;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
        this.gameId = gameId;
        this.url = url;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public static GameInvitation create(UUID inviterId, UUID inviteeId, UUID gameId, String url) {
        return new GameInvitation(
                InvitationId.generate(),
                inviterId,
                inviteeId,
                gameId,
                url,
                InvitationStatus.PENDING,
                LocalDateTime.now(),
                null
        );
    }

    public static GameInvitation reconstitute(InvitationId id, UUID inviterId, UUID inviteeId, UUID gameId, String url,
                                              InvitationStatus status, LocalDateTime createdAt, LocalDateTime respondedAt) {
        return new GameInvitation(id, inviterId, inviteeId, gameId, url, status, createdAt, respondedAt);
    }

    public void accept() {
        if (this.status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Invitation is not pending");
        }
        if (isExpired()) {
            this.status = InvitationStatus.EXPIRED;
            throw new IllegalStateException("Invitation has expired");
        }
        this.status = InvitationStatus.ACCEPTED;
        this.respondedAt = LocalDateTime.now();
    }

    public void reject() {
        if (this.status != InvitationStatus.PENDING) {
            throw new IllegalStateException("Invitation is not pending");
        }
        this.status = InvitationStatus.REJECTED;
        this.respondedAt = LocalDateTime.now();
    }

    public void expire() {
        if (this.status == InvitationStatus.PENDING) {
            this.status = InvitationStatus.EXPIRED;
            this.respondedAt = LocalDateTime.now();
        }
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(createdAt.plusMinutes(EXPIRATION_MINUTES));
    }

    public InvitationId id() { return id; }
    public UUID inviterId() { return inviterId; }
    public UUID inviteeId() { return inviteeId; }
    public UUID gameId() { return gameId; }
    public String url() { return url; }
    public InvitationStatus status() { return status; }
    public LocalDateTime createdAt() { return createdAt; }
    public LocalDateTime respondedAt() { return respondedAt; }
}
