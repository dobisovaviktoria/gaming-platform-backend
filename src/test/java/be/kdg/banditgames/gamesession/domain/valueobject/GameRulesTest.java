package be.kdg.banditgames.gamesession.domain.valueobject;

import be.kdg.banditgames.gamesession.domain.exceptions.InvalidPlayerNumberException;
import be.kdg.banditgames.gamesession.domain.exceptions.NoIdException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {

    @Test
    void shouldCreateValidGameRules() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        int maxPlayers = 4;

        //Act
        GameRules rules = new GameRules(gameId, maxPlayers);

        //Assert
        assertNotNull(rules);
        assertEquals(gameId, rules.gameId());
        assertEquals(maxPlayers, rules.maxPlayers());
    }

    @Test
    void shouldNotCreateGameRulesWithNullGameId() {
        //Arrange
        int maxPlayers = 4;

        //Act & Assert
        assertThrows(NoIdException.class, () -> new GameRules(null, maxPlayers));
    }

    @Test
    void shouldNotCreateGameRulesWithLessThanTwoPlayers() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        int maxPlayers = 1;

        //Act & Assert
        assertThrows(InvalidPlayerNumberException.class, () ->
                new GameRules(gameId, maxPlayers)
        );
    }

    @Test
    void shouldNotCreateGameRulesWithZeroPlayers() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        int maxPlayers = 0;

        //Act & Assert
        assertThrows(InvalidPlayerNumberException.class, () ->
                new GameRules(gameId, maxPlayers)
        );
    }

    @Test
    void shouldCreateGameRulesWithExactlyTwoPlayers() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        int maxPlayers = 2;

        //Act
        GameRules rules = new GameRules(gameId, maxPlayers);

        //Assert
        assertEquals(2, rules.maxPlayers());
    }
}
