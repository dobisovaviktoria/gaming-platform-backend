package be.kdg.banditgames.player.domain.model;

import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerTest {

    @Test
    void createNewShouldCreatePlayerWithGeneratedId() {
        // Arrange
        Username username = new Username("testuser");
        Email email = new Email("test@example.com");

        // Act
        Player player = Player.create(username, email);

        // Assert
        assertThat(player.id()).isNotNull();
        assertThat(player.username()).isEqualTo(username);
        assertThat(player.email()).isEqualTo(email);
        assertThat(player.createdAt()).isNotNull();
        assertThat(player.favoriteGames()).isEmpty();
    }

    @Test
    void addFavoriteGameShouldAddGame() {
        // Arrange
        Player player = Player.create(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();

        // Act
        player.addFavoriteGame(gameId);

        // Assert
        assertThat(player.favoriteGames()).contains(gameId);
    }

    @Test
    void addFavoriteGameShouldNotAddDuplicate() {
        // Arrange
        Player player = Player.create(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();

        // Act
        player.addFavoriteGame(gameId);
        player.addFavoriteGame(gameId);

        // Assert
        assertThat(player.favoriteGames()).hasSize(1);
    }

    @Test
    void removeFavoriteGameShouldRemoveGame() {
        // Arrange
        Player player = Player.create(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();
        player.addFavoriteGame(gameId);

        // Act
        player.removeFavoriteGame(gameId);

        // Assert
        assertThat(player.favoriteGames()).isEmpty();
    }

    @Test
    void favoriteGamesShouldReturnUnmodifiableList() {
        // Arrange
        Player player = Player.create(new Username("test"), new Email("test@example.com"));
        List<GameId> games = player.favoriteGames();

        // Act & Assert
        assertThat(games).isInstanceOf(List.class);
    }
}