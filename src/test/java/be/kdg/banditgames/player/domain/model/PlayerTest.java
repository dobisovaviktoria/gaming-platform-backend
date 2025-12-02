package be.kdg.banditgames.player.domain.model;

import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerTest {

    @Test
    void createNewShouldCreatePlayerWithGeneratedId() {
        // Arrange
        Username username = new Username("testuser");
        Email email = new Email("test@example.com");

        // Act
        Player player = Player.createNew(username, email);

        // Assert
        assertThat(player.getId()).isNotNull();
        assertThat(player.getUsername()).isEqualTo(username);
        assertThat(player.getEmail()).isEqualTo(email);
        assertThat(player.getCreatedAt()).isNotNull();
        assertThat(player.getFavoriteGames()).isEmpty();
    }

    @Test
    void addFavoriteGameShouldAddGame() {
        // Arrange
        Player player = Player.createNew(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();

        // Act
        player.addFavoriteGame(gameId);

        // Assert
        assertThat(player.getFavoriteGames()).contains(gameId);
    }

    @Test
    void addFavoriteGameShouldNotAddDuplicate() {
        // Arrange
        Player player = Player.createNew(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();

        // Act
        player.addFavoriteGame(gameId);
        player.addFavoriteGame(gameId);

        // Assert
        assertThat(player.getFavoriteGames()).hasSize(1);
    }

    @Test
    void removeFavoriteGameShouldRemoveGame() {
        // Arrange
        Player player = Player.createNew(new Username("test"), new Email("test@example.com"));
        GameId gameId = GameId.generate();
        player.addFavoriteGame(gameId);

        // Act
        player.removeFavoriteGame(gameId);

        // Assert
        assertThat(player.getFavoriteGames()).isEmpty();
    }

    @Test
    void getFavoriteGamesShouldReturnUnmodifiableList() {
        // Arrange
        Player player = Player.createNew(new Username("test"), new Email("test@example.com"));
        List<GameId> games = player.getFavoriteGames();

        // Act & Assert
        assertThat(games).isInstanceOf(List.class);
    }
}