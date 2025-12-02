package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionControllerTest {

    @Mock
    private GameSessionRepositoryPort sessionRepo;

    @Mock
    private CompleteGameSessionUseCase completeSessionUseCase;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private GameSessionController gameSessionController;

    @Test
    void createSessionShouldCreateAndReturnSession() {
        // Arrange
        String gameId = "game-123";
        UUID playerId1 = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        List<UUID> playerIds = Arrays.asList(playerId1, playerId2);

        GameSessionController.CreateSessionRequest request =
                new GameSessionController.CreateSessionRequest(gameId, playerIds);

        when(sessionRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ResponseEntity<GameSessionController.CreateSessionResponse> response =
                gameSessionController.createSession(request, authentication);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().gameId()).isEqualTo(gameId);
        assertThat(response.getBody().playerIds()).containsExactlyInAnyOrder(playerId1, playerId2);
        verify(sessionRepo).save(any());
    }

    @Test
    void completeSessionShouldCompleteSession() {
        // Arrange
        UUID sessionId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        GameSessionController.CompleteSessionRequest request =
                new GameSessionController.CompleteSessionRequest(winnerId);

        // Act
        ResponseEntity<Void> response = gameSessionController.completeSession(
                sessionId, request, authentication
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(completeSessionUseCase).completeSession(sessionId, winnerId);
    }
}
