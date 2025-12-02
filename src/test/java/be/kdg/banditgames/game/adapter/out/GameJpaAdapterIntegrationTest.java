package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class GameJpaAdapterIntegrationTest {

    @Autowired
    private GameJpaAdapter gameJpaAdapter;

    private Game testGame;

    @BeforeEach
    void setUp() {
        testGame = Game.crateGame(
                new GameId(UUID.randomUUID()),
                4,
                "Test Game",
                true
        );
        testGame = gameJpaAdapter.save(testGame);
    }

    @Test
    void testFindAllAvailableGames() {
        // Act
        List<Game> games = gameJpaAdapter.findAllAvailableGames();

        // Assert
        assertThat(games).isNotEmpty();
        assertThat(games).extracting(Game::getDescription).contains("Test Game");
    }

    @Test
    void testFindById() {
        // Act
        Optional<Game> found = gameJpaAdapter.findById(testGame.getId());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getDescription()).isEqualTo("Test Game");
    }

    @Test
    void testExistsById() {
        // Act
        boolean exists = gameJpaAdapter.existsById(testGame.getId());

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void testSaveNewGame() {
        // Arrange
        Game newGame = Game.crateGame(
                new GameId(UUID.randomUUID()),
                2,
                "Another test game",
                true
        );

        // Act
        Game saved = gameJpaAdapter.save(newGame);

        // Assert
        assertThat(saved.getId()).isEqualTo(newGame.getId());
        assertThat(saved.getDescription()).isEqualTo("Another test game");
    }
}