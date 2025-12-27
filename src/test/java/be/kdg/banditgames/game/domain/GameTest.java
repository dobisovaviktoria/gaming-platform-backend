package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.exceptions.InvalidPlayerNumberException;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void shouldCreateGameWithValidData() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Chess";
        String url = "https://example.com/chess";
        String pictureUrl = "https://example.com/chess.png";
        String description = "Classic chess game";
        String rules = "Standard chess rules";
        int maxPlayers = 2;

        //Act
        Game game = Game.create(owner, name, url, pictureUrl, description, rules, maxPlayers);

        //Assert
        assertNotNull(game.id());
        assertEquals(owner, game.owner());
        assertEquals(name, game.name());
        assertEquals(url, game.url());
        assertEquals(pictureUrl, game.pictureUrl());
        assertEquals(description, game.description());
        assertEquals(rules, game.rules());
        assertEquals(maxPlayers, game.maxPlayers());
    }

    @Test
    void shouldRetrieveGameWithExistingId() {
        //Arrange
        GameId id = GameId.generate();
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Poker";
        String url = "https://example.com/poker";
        String pictureUrl = "https://example.com/poker.png";
        String description = "Card game";
        String rules = "Texas Hold'em rules";
        int maxPlayers = 8;
        boolean approved = true;

        //Act
        Game game = Game.retrieve(id, owner, name, url, pictureUrl, description, rules, maxPlayers, approved);

        //Assert
        assertEquals(id, game.id());
        assertEquals(owner, game.owner());
        assertEquals(name, game.name());
        assertEquals(maxPlayers, game.maxPlayers());
    }

    @Test
    void shouldNotCreateGameWithZeroPlayers() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Invalid Game";
        String url = "https://example.com/invalid";
        int maxPlayers = 0;

        //Act & Assert
        assertThrows(InvalidPlayerNumberException.class, () ->
                Game.create(owner, name, url, null, null, null, maxPlayers)
        );
    }

    @Test
    void shouldNotCreateGameWithNegativePlayers() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Invalid Game";
        String url = "https://example.com/invalid";
        int maxPlayers = -5;

        //Act & Assert
        assertThrows(InvalidPlayerNumberException.class, () ->
                Game.create(owner, name, url, null, null, null, maxPlayers)
        );
    }

    @Test
    void shouldNotCreateGameWithNullOwner() {
        //Arrange
        String name = "Chess";
        String url = "https://example.com/chess";
        int maxPlayers = 2;

        //Act & Assert
        assertThrows(NullPointerException.class, () ->
                Game.create(null, name, url, null, null, null, maxPlayers)
        );
    }

    @Test
    void shouldNotCreateGameWithNullName() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String url = "https://example.com/game";
        int maxPlayers = 2;

        //Act & Assert
        assertThrows(NullPointerException.class, () ->
                Game.create(owner, null, url, null, null, null, maxPlayers)
        );
    }

    @Test
    void shouldNotCreateGameWithNullUrl() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Chess";
        int maxPlayers = 2;

        //Act & Assert
        assertThrows(NullPointerException.class, () ->
                Game.create(owner, name, null, null, null, null, maxPlayers)
        );
    }

    @Test
    void shouldCreateGameWithNullOptionalFields() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Simple Game";
        String url = "https://example.com/simple";
        int maxPlayers = 4;

        //Act
        Game game = Game.create(owner, name, url, null, null, null, maxPlayers);

        //Assert
        assertNotNull(game);
        assertNull(game.pictureUrl());
        assertNull(game.description());
        assertNull(game.rules());
    }

    @Test
    void shouldCreateGameWithSinglePlayer() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        String name = "Solitaire";
        String url = "https://example.com/solitaire";
        int maxPlayers = 1;

        //Act
        Game game = Game.create(owner, name, url, null, null, null, maxPlayers);

        //Assert
        assertEquals(1, game.maxPlayers());
    }
}