package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.RetrieveGamesUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    private RetrieveGamesUseCase retrieveGamesUseCase;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private GameController gameController;

    @Test
    void getAvailableGamesShouldReturnGamesWhenGamesExist() {
        // Arrange
        Game game1 = Game.create(new GameId(UUID.randomUUID()), 2, "Tic Tac Toe", true);
        Game game2 = Game.create(new GameId(UUID.randomUUID()), 4, "Chess", true);
        List<Game> games = Arrays.asList(game1, game2);

        when(retrieveGamesUseCase.retrieveAvailableGames()).thenReturn(games);

        // Act
        ResponseEntity<List<GameController.GameResponse>> response =
                gameController.getAvailableGames(authentication);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).gameId()).isEqualTo(game1.id().toString());
        assertThat(response.getBody().get(0).maxPlayers()).isEqualTo(2);
        assertThat(response.getBody().get(0).description()).isEqualTo("Tic Tac Toe");
        verify(retrieveGamesUseCase).retrieveAvailableGames();
    }

    @Test
    void getAvailableGamesShouldReturnEmptyListWhenNoGamesAvailable() {
        // Arrange
        when(retrieveGamesUseCase.retrieveAvailableGames()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<GameController.GameResponse>> response =
                gameController.getAvailableGames(authentication);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
        verify(retrieveGamesUseCase).retrieveAvailableGames();
    }
}