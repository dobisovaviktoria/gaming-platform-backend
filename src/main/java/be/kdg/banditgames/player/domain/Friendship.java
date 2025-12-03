package be.kdg.banditgames.player.domain;


import be.kdg.banditgames.player.domain.exceptions.FriendshipNotPendingException;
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

    private Friendship(FriendshipId id, PlayerId requesterId, PlayerId recipientId,
                      FriendshipStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "Friendship ID cannot be null");
        this.requesterId = Objects.requireNonNull(requesterId, "Requester ID cannot be null");
        this.recipientId = Objects.requireNonNull(recipientId, "Recipient ID cannot be null");
        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.updatedAt = updatedAt;
    }

    public static Friendship createPending(PlayerId requesterId, PlayerId recipientId) {
        return new Friendship(
                FriendshipId.generate(),
                requesterId,
                recipientId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );
    }

    public static Friendship create(PlayerId requesterId, PlayerId recipientId, FriendshipStatus status) {
        return new Friendship(
                FriendshipId.generate(),
                requesterId,
                recipientId,
                status,
                LocalDateTime.now(),
                null
        );
    }

    public static Friendship retrievedRequest(FriendshipId id,
                                              PlayerId requesterId,
                                              PlayerId recipientId,
                                              FriendshipStatus status,
                                              LocalDateTime createdAt,
                                              LocalDateTime updatedAt) {
        return new Friendship(id, requesterId, recipientId, status, createdAt, updatedAt);
    }

    public void accept() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new FriendshipNotPendingException("Only pending friendships can be accepted");
        }
        this.status = FriendshipStatus.ACCEPTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new FriendshipNotPendingException("Only pending friendships can be rejected");
        }
        this.status = FriendshipStatus.REJECTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.updatedAt = LocalDateTime.now();
    }

    public FriendshipId id() { return id; }
    public PlayerId requesterId() { return requesterId; }
    public PlayerId recipientId() { return recipientId; }
    public FriendshipStatus status() { return status; }
    public LocalDateTime createdAt() { return createdAt; }
    public LocalDateTime updatedAt() { return updatedAt; }
}
