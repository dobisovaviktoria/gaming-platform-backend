package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import be.kdg.banditgames.game.port.out.GameRepositoryPort;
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
class GameQueryServiceImplTest {

    @Mock
    private GameRepositoryPort gameRepositoryPort;

    @InjectMocks
    private GameQueryServiceImpl gameQueryService;

    @Test
    void getAvailableGamesShouldReturnAllAvailableGames() {
        // Arrange
        Game game1 = Game.crateGame(new GameId(UUID.randomUUID()), 2, "Tic Tac Toe", true);
        Game game2 = Game.crateGame(new GameId(UUID.randomUUID()), 4, "Chess", true);
        List<Game> games = Arrays.asList(game1, game2);

        when(gameRepositoryPort.findAllAvailableGames()).thenReturn(games);

        // Act
        List<Game> result = gameQueryService.getAvailableGames();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(game1, game2);
        verify(gameRepositoryPort).findAllAvailableGames();
    }

    @Test
    void getGameByIdShouldReturnGameWhenExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        Game game = Game.crateGame(gameId, 2, "Test Game", true);

        when(gameRepositoryPort.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        Optional<Game> result = gameQueryService.getGameById(gameId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(game);
    }

    @Test
    void getGameByIdShouldReturnEmptyWhenNotExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());

        when(gameRepositoryPort.findById(gameId)).thenReturn(Optional.empty());

        // Act
        Optional<Game> result = gameQueryService.getGameById(gameId);

        // Assert
        assertThat(result).isEmpty();
    }
}