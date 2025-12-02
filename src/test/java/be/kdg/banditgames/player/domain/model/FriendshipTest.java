package be.kdg.banditgames.player.domain.model;

import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FriendshipTest {

    @Test
    void createRequestShouldCreatePendingFriendship() {
        // Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();

        // Act
        Friendship friendship = Friendship.createRequest(requesterId, recipientId);

        // Assert
        assertThat(friendship.getId()).isNotNull();
        assertThat(friendship.getRequesterId()).isEqualTo(requesterId);
        assertThat(friendship.getRecipientId()).isEqualTo(recipientId);
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.PENDING);
        assertThat(friendship.getCreatedAt()).isNotNull();
        assertThat(friendship.getUpdatedAt()).isNull();
    }

    @Test
    void acceptShouldChangeStatusToAccepted() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());

        // Act
        friendship.accept();

        // Assert
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(friendship.getUpdatedAt()).isNotNull();
    }

    @Test
    void acceptShouldThrowExceptionWhenNotPending() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());
        friendship.accept();

        // Act & Assert
        assertThatThrownBy(() -> friendship.accept())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only pending friendships can be accepted");
    }

    @Test
    void rejectShouldChangeStatusToRejected() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());

        // Act
        friendship.reject();

        // Assert
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.REJECTED);
        assertThat(friendship.getUpdatedAt()).isNotNull();
    }

    @Test
    void rejectShouldThrowExceptionWhenNotPending() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());
        friendship.reject();

        // Act & Assert
        assertThatThrownBy(() -> friendship.reject())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only pending friendships can be rejected");
    }

    @Test
    void blockShouldChangeStatusToBlocked() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());

        // Act
        friendship.block();

        // Assert
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
        assertThat(friendship.getUpdatedAt()).isNotNull();
    }

    @Test
    void blockShouldWorkFromAnyStatus() {
        // Arrange
        Friendship friendship = Friendship.createRequest(PlayerId.generate(), PlayerId.generate());
        friendship.accept();

        // Act
        friendship.block();

        // Assert
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
    }
}