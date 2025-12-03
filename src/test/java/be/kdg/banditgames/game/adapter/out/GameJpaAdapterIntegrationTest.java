package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.game.GameJpaAdapter;
import be.kdg.banditgames.game.domain.Game;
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
        testGame = Game.create(
                new GameId(UUID.randomUUID()),
                4,
                "Test Game",
                true
        );
        testGame = gameJpaAdapter.save(testGame);
    }

    @Test
    void testLoadAllAvailableGames() {
        // Act
        List<Game> games = gameJpaAdapter.loadAllAvailableGames();

        // Assert
        assertThat(games).isNotEmpty();
        assertThat(games).extracting(Game::description).contains("Test Game");
    }

    @Test
    void testLoadById() {
        // Act
        Optional<Game> found = gameJpaAdapter.findById(testGame.id());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().description()).isEqualTo("Test Game");
    }

    @Test
    void testExistsById() {
        // Act
        boolean exists = gameJpaAdapter.existsById(testGame.id());

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void testSaveNewGame() {
        // Arrange
        Game newGame = Game.create(
                new GameId(UUID.randomUUID()),
                2,
                "Another test game",
                true
        );

        // Act
        Game saved = gameJpaAdapter.save(newGame);

        // Assert
        assertThat(saved.id()).isEqualTo(newGame.id());
        assertThat(saved.description()).isEqualTo("Another test game");
    }
}