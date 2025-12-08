package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.exceptions.FriendshipNotPendingException;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FriendshipTest {
    @Test
    void shouldCreatePendingFriendship() {
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();

        Friendship friendship = Friendship.createPending(requesterId, recipientId);

        assertEquals(requesterId, friendship.requesterId());
        assertEquals(recipientId, friendship.recipientId());
        assertEquals(FriendshipStatus.PENDING, friendship.status());
        assertNotNull(friendship.createdAt());
        assertNull(friendship.updatedAt());
    }

    @Test
    void shouldCreateFriendshipWithStatus() {
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();

        Friendship friendship = Friendship.create(requesterId, recipientId, FriendshipStatus.BLOCKED);

        assertEquals(FriendshipStatus.BLOCKED, friendship.status());
    }

    @Test
    void shouldAcceptPendingFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());

        friendship.accept();

        assertEquals(FriendshipStatus.ACCEPTED, friendship.status());
        assertNotNull(friendship.updatedAt());
    }

    @Test
    void shouldNotAcceptNonPendingFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());
        friendship.accept();

        assertThrows(FriendshipNotPendingException.class, friendship::accept);
    }

    @Test
    void shouldRejectPendingFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());

        friendship.reject();

        assertEquals(FriendshipStatus.REJECTED, friendship.status());
        assertNotNull(friendship.updatedAt());
    }

    @Test
    void shouldNotRejectNonPendingFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());
        friendship.accept();

        assertThrows(FriendshipNotPendingException.class, friendship::reject);
    }

    @Test
    void shouldBlockFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());

        friendship.block();

        assertEquals(FriendshipStatus.BLOCKED, friendship.status());
        assertNotNull(friendship.updatedAt());
    }

    @Test
    void shouldBlockAcceptedFriendship() {
        Friendship friendship = Friendship.createPending(PlayerId.generate(), PlayerId.generate());
        friendship.accept();

        friendship.block();

        assertEquals(FriendshipStatus.BLOCKED, friendship.status());
    }
}
