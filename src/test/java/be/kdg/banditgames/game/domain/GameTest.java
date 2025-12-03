package be.kdg.banditgames.game.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameTest {

    @Test
    void createGameShouldCreate() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        int maxPlayers = 4;
        String description = "Test Game";
        boolean isAvailable = true;

        // Act
        Game game = Game.create(gameId, maxPlayers, description, isAvailable);

        // Assert
        assertThat(game.id()).isEqualTo(gameId);
        assertThat(game.maxPlayers()).isEqualTo(maxPlayers);
        assertThat(game.description()).isEqualTo(description);
        assertThat(game.isAvailable()).isTrue();
    }

    @Test
    void createGameShouldCreateUnavailable() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());

        // Act
        Game game = Game.create(gameId, 2, "Unavailable Game", false);

        // Assert
        assertThat(game.isAvailable()).isFalse();
    }
}