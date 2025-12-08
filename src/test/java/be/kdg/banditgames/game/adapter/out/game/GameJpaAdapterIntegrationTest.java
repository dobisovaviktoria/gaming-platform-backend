package be.kdg.banditgames.game.adapter.out.game;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class GameJpaAdapterIntegrationTest {

    @Autowired
    private GameJpaAdapter sut;

    @Autowired
    private GameJpaRepository gameRepository;

    @AfterEach
    void tearDown() {
        gameRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindGame() {
        //Arrange
        Game game = Game.create(
                new OwnerId(UUID.randomUUID()),
                "Chess",
                "https://example.com/chess",
                "https://example.com/chess.png",
                "Classic game",
                "Standard rules",
                2
        );

        //Act
        Game savedGame = sut.save(game);
        Optional<Game> foundGame = sut.findById(UUID.fromString(savedGame.id().toString()));

        //Assert
        assertTrue(foundGame.isPresent());
        assertEquals(savedGame.id(), foundGame.get().id());
        assertEquals("Chess", foundGame.get().name());
        assertEquals(2, foundGame.get().maxPlayers());
    }

    @Test
    void shouldFindAllGames() {
        gameRepository.deleteAll();
        //Arrange
        Game game1 = Game.create(new OwnerId(UUID.randomUUID()), "Chess", "https://example.com/chess", "/picture1", "Description1", "You should know", 2);
        Game game2 = Game.create(new OwnerId(UUID.randomUUID()), "Poker", "https://example.com/poker", "/picture2", "Description2", "You should know", 8);
        sut.save(game1);
        sut.save(game2);

        //Act
        List<Game> games = sut.findAll();

        //Assert
        assertNotNull(games);
        assertEquals(2, games.size());
    }

    @Test
    void shouldReturnEmptyWhenGameNotFound() {
        //Arrange
        UUID nonExistentId = UUID.randomUUID();

        //Act
        Optional<Game> result = sut.findById(nonExistentId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCheckIfGameExists() {
        //Arrange
        Game game = Game.create(new OwnerId(UUID.randomUUID()), "Chess", "https://example.com/chess", "/picture", "description", "You should know", 2);
        Game savedGame = sut.save(game);
        UUID gameId = UUID.fromString(savedGame.id().toString());

        //Act
        boolean exists = sut.existsById(gameId);

        //Assert
        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseForNonExistentGame() {
        //Arrange
        UUID nonExistentId = UUID.randomUUID();

        //Act
        boolean exists = sut.existsById(nonExistentId);

        //Assert
        assertFalse(exists);
    }
}