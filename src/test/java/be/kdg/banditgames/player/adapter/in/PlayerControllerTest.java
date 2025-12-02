package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.player.adapter.in.dto.PlayerDTOMapper;
import be.kdg.banditgames.player.adapter.in.dto.PlayerProfileResponse;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.port.in.PlayerCommandService;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerControllerTest {

    @Mock
    private PlayerQueryService playerQueryService;

    @Mock
    private PlayerCommandService playerCommandService;

    @Mock
    private PlayerDTOMapper mapper;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private PlayerController playerController;

    @Test
    void getCurrentPlayerShouldReturnPlayerProfile() {
        // Arrange
        Player player = createTestPlayer();
        PlayerProfileResponse response = new PlayerProfileResponse(
                player.getId().toString(),
                player.getUsername().value(),
                player.getEmail().value(),
                Collections.emptyList()
        );

        when(jwt.getClaimAsString("sub")).thenReturn("auth-123");
        when(jwt.getClaimAsString("email")).thenReturn("test@test.com");
        when(jwt.getClaimAsString("preferred_username")).thenReturn("testuser");
        when(playerQueryService.getCurrentPlayer(any())).thenReturn(player);
        when(mapper.toProfileResponse(player)).thenReturn(response);

        // Act
        ResponseEntity<PlayerProfileResponse> result = playerController.getCurrentPlayer(jwt);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(response);
        verify(playerQueryService).getCurrentPlayer(any());
    }

    @Test
    void sendFriendRequestShouldReturnFriendship() {
        // Arrange
        Player player = createTestPlayer();
        PlayerId recipientId = PlayerId.generate();
        Friendship friendship = Friendship.createRequest(player.getId(), recipientId);

        when(jwt.getClaimAsString("sub")).thenReturn("auth-123");
        when(jwt.getClaimAsString("email")).thenReturn("test@test.com");
        when(jwt.getClaimAsString("preferred_username")).thenReturn("testuser");
        when(playerQueryService.getCurrentPlayer(any())).thenReturn(player);
        when(playerCommandService.sendFriendRequest(any())).thenReturn(friendship);

        // Act
        ResponseEntity<?> result = playerController.sendFriendRequest(
                recipientId.toString(), jwt
        );

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(playerCommandService).sendFriendRequest(any());
    }

    @Test
    void addFavoriteGameShouldReturnOk() {
        // Arrange
        Player player = createTestPlayer();
        GameId gameId = GameId.generate();

        when(jwt.getClaimAsString("sub")).thenReturn("auth-123");
        when(jwt.getClaimAsString("email")).thenReturn("test@test.com");
        when(jwt.getClaimAsString("preferred_username")).thenReturn("testuser");
        when(playerQueryService.getCurrentPlayer(any())).thenReturn(player);

        // Act
        ResponseEntity<Void> result = playerController.addFavoriteGame(gameId.toString(), jwt);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(playerCommandService).addFavoriteGame(any());
    }

    @Test
    void removeFavoriteGameShouldReturnOk() {
        // Arrange
        Player player = createTestPlayer();
        GameId gameId = GameId.generate();

        when(jwt.getClaimAsString("sub")).thenReturn("auth-123");
        when(jwt.getClaimAsString("email")).thenReturn("test@test.com");
        when(jwt.getClaimAsString("preferred_username")).thenReturn("testuser");
        when(playerQueryService.getCurrentPlayer(any())).thenReturn(player);

        // Act
        ResponseEntity<Void> result = playerController.removeFavoriteGame(gameId.toString(), jwt);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(playerCommandService).removeFavoriteGame(any());
    }

    private Player createTestPlayer() {
        return new Player(
                PlayerId.generate(),
                new Username("testuser"),
                new Email("test@test.com"),
                LocalDateTime.now(),
                new ArrayList<>()
        );
    }
}
