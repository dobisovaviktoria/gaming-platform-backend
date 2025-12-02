package be.kdg.banditgames.game.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameTest {

    @Test
    void crateGameShouldCreateGame() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        int maxPlayers = 4;
        String description = "Test Game";
        boolean isAvailable = true;

        // Act
        Game game = Game.crateGame(gameId, maxPlayers, description, isAvailable);

        // Assert
        assertThat(game.getId()).isEqualTo(gameId);
        assertThat(game.getMaxPlayers()).isEqualTo(maxPlayers);
        assertThat(game.getDescription()).isEqualTo(description);
        assertThat(game.isAvailable()).isTrue();
    }

    @Test
    void crateGameShouldCreateUnavailableGame() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());

        // Act
        Game game = Game.crateGame(gameId, 2, "Unavailable Game", false);

        // Assert
        assertThat(game.isAvailable()).isFalse();
    }
}