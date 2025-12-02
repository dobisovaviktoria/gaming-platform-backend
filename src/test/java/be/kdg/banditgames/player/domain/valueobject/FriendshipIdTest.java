package be.kdg.banditgames.player.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FriendshipIdTest {

    @Test
    void generateShouldCreateNewFriendshipId() {
        // Act
        FriendshipId id1 = FriendshipId.generate();
        FriendshipId id2 = FriendshipId.generate();

        // Assert
        assertThat(id1.value()).isNotNull();
        assertThat(id1.value()).isNotEqualTo(id2.value());
    }

    @Test
    void fromStringShouldCreateFriendshipIdFromString() {
        // Arrange
        String uuidString = UUID.randomUUID().toString();

        // Act
        FriendshipId friendshipId = FriendshipId.fromString(uuidString);

        // Assert
        assertThat(friendshipId.value().toString()).isEqualTo(uuidString);
    }
}
