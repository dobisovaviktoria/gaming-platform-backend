package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    @Test
    void shouldCreateNewPlayer() {
        Username username = new Username("TestPlayer");
        Email email = new Email("test@example.com");

        Player player = Player.create(username, email);

        assertNotNull(player.id());
        assertEquals(username, player.username());
        assertEquals(email, player.email());
        assertNotNull(player.createdAt());
        assertTrue(player.favoriteGames().isEmpty());
    }

    @Test
    void shouldRetrieveExistingPlayer() {
        PlayerId id = PlayerId.generate();
        Username username = new Username("TestPlayer");
        Email email = new Email("test@example.com");
        LocalDateTime createdAt = LocalDateTime.now();
        List<GameId> favoriteGames = List.of(new GameId(UUID.randomUUID()));

        Player player = Player.retrieve(id, username, email, createdAt, favoriteGames);

        assertEquals(id, player.id());
        assertEquals(username, player.username());
        assertEquals(favoriteGames.size(), player.favoriteGames().size());
    }

    @Test
    void shouldAddFavoriteGame() {
        Player player = Player.create(new Username("TestPlayer"), new Email("test@example.com"));
        GameId gameId = new GameId(UUID.randomUUID());

        player.addFavoriteGame(gameId);

        assertTrue(player.favoriteGames().contains(gameId));
    }

    @Test
    void shouldNotAddDuplicateFavoriteGame() {
        Player player = Player.create(new Username("TestPlayer"), new Email("test@example.com"));
        GameId gameId = new GameId(UUID.randomUUID());

        player.addFavoriteGame(gameId);
        player.addFavoriteGame(gameId);

        assertEquals(1, player.favoriteGames().size());
    }

    @Test
    void shouldRemoveFavoriteGame() {
        Player player = Player.create(new Username("TestPlayer"), new Email("test@example.com"));
        GameId gameId = new GameId(UUID.randomUUID());
        player.addFavoriteGame(gameId);

        player.removeFavoriteGame(gameId);

        assertFalse(player.favoriteGames().contains(gameId));
    }

    @Test
    void shouldThrowExceptionWhenAddingNullGameId() {
        Player player = Player.create(new Username("TestPlayer"), new Email("test@example.com"));

        assertThrows(NullPointerException.class, () -> player.addFavoriteGame(null));
    }

    @Test
    void shouldMakeFavoriteGamesImmutable() {
        Player player = Player.create(new Username("TestPlayer"), new Email("test@example.com"));
        List<GameId> favoriteGames = player.favoriteGames();

        assertThrows(UnsupportedOperationException.class,
                () -> favoriteGames.add(new GameId(UUID.randomUUID())));
    }
}

