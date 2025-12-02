package be.kdg.banditgames.player.adapter.in.dto;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerDTOMapperTest {

    private final PlayerDTOMapper mapper = new PlayerDTOMapper();

    @Test
    void toProfileResponseShouldMapCorrectly() {
        // Arrange
        GameId gameId = GameId.generate();
        Player player = new Player(
                PlayerId.generate(),
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>(List.of(gameId))
        );

        // Act
        PlayerProfileResponse response = mapper.toProfileResponse(player);

        // Assert
        assertThat(response.playerId()).isEqualTo(player.getId().toString());
        assertThat(response.username()).isEqualTo("testuser");
        assertThat(response.email()).isEqualTo("test@test.com");
        assertThat(response.favoriteGameIds()).contains(gameId.toString());
    }

    @Test
    void toBasicResponseShouldMapCorrectly() {
        // Arrange
        Player player = new Player(
                PlayerId.generate(),
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>()
        );

        // Act
        PlayerBasicInfoResponse response = mapper.toBasicResponse(player);

        // Assert
        assertThat(response.playerId()).isEqualTo(player.getId().toString());
        assertThat(response.username()).isEqualTo("testuser");
    }

    @Test
    void toSearchResponseShouldMapWithConnectionStatus() {
        // Arrange
        Player player = new Player(
                PlayerId.generate(),
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>()
        );
        PlayerWithStatus playerWithStatus = new PlayerWithStatus(player, true);

        // Act
        PlayerSearchResponse response = mapper.toSearchResponse(playerWithStatus);

        // Assert
        assertThat(response.playerId()).isEqualTo(player.getId().toString());
        assertThat(response.username()).isEqualTo("testuser");
        assertThat(response.alreadyConnected()).isTrue();
    }

    @Test
    void toFriendshipResponseShouldMapCorrectly() {
        // Arrange
        Friendship friendship = Friendship.createRequest(
                PlayerId.generate(),
                PlayerId.generate()
        );

        // Act
        FriendshipResponse response = mapper.toFriendshipResponse(friendship);

        // Assert
        assertThat(response.friendshipId()).isEqualTo(friendship.getId().toString());
        assertThat(response.requesterId()).isEqualTo(friendship.getRequesterId().toString());
        assertThat(response.recipientId()).isEqualTo(friendship.getRecipientId().toString());
        assertThat(response.status()).isEqualTo("PENDING");
    }
}