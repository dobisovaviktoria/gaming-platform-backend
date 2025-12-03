package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetrieveGamesUseCaseImplTest {

    @Mock
    private LoadGamePort loadGamePort;

    @InjectMocks
    private RetrieveGamesUseCaseImpl gameQueryService;

    @Test
    void retrieveAvailableGamesShouldReturnAllAvailableGames() {
        // Arrange
        Game game1 = Game.create(new GameId(UUID.randomUUID()), 2, "Tic Tac Toe", true);
        Game game2 = Game.create(new GameId(UUID.randomUUID()), 4, "Chess", true);
        List<Game> games = Arrays.asList(game1, game2);

        when(loadGamePort.loadAllAvailableGames()).thenReturn(games);

        // Act
        List<Game> result = gameQueryService.retrieveAvailableGames();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(game1, game2);
        verify(loadGamePort).loadAllAvailableGames();
    }

    @Test
    void retrieveGameByIdShouldReturnGameWhenExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        Game game = Game.create(gameId, 2, "Test Game", true);

        when(loadGamePort.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        Optional<Game> result = gameQueryService.retrieveGameById(gameId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(game);
    }

    @Test
    void retrieveGameByIdShouldReturnEmptyWhenNotExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());

        when(loadGamePort.findById(gameId)).thenReturn(Optional.empty());

        // Act
        Optional<Game> result = gameQueryService.retrieveGameById(gameId);

        // Assert
        assertThat(result).isEmpty();
    }
}