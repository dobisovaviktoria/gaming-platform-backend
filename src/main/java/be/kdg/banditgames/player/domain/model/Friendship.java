package be.kdg.banditgames.player.domain.model;


import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.time.LocalDateTime;
import java.util.Objects;

public class Friendship {
    private final FriendshipId id;
    private final PlayerId requesterId;
    private final PlayerId recipientId;
    private FriendshipStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;



    public Friendship(FriendshipId id, PlayerId requesterId, PlayerId recipientId,
                      FriendshipStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "Friendship ID cannot be null");
        this.requesterId = Objects.requireNonNull(requesterId, "Requester ID cannot be null");
        this.recipientId = Objects.requireNonNull(recipientId, "Recipient ID cannot be null");
        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.updatedAt = updatedAt;
    }

    // Factory method for domain creation
    public static Friendship createRequest(PlayerId requesterId, PlayerId recipientId) {
        return new Friendship(
                FriendshipId.generate(),
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );
    }

    // Domain methods
    public void accept() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Only pending friendships can be accepted");
        }
        this.status = FriendshipStatus.ACCEPTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Only pending friendships can be rejected");
        }
        this.status = FriendshipStatus.REJECTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public FriendshipId getId() { return id; }
    public PlayerId getRequesterId() { return requesterId; }
    public PlayerId getRecipientId() { return recipientId; }
    public FriendshipStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
