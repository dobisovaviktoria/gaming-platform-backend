package be.kdg.banditgames.player.adapter.out.player;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
class PlayerJpaAdapterIntegrationTest {
    @Autowired
    private PlayerJpaAdapter sut;
    @Autowired
    private PlayerJpaRepository playerJpaRepository;

    private Player testPlayer;
    private String testAuthId;

    @BeforeEach
    void setUp() {
        testAuthId = UUID.randomUUID().toString();
        testPlayer = Player.create(new Username("TestUser"), new Email("test@example.com"));
        sut.savePlayer(testPlayer, testAuthId);
    }

    @AfterEach
    void tearDown() {
        playerJpaRepository.deleteAll();
    }

    @Test
    void shouldFindPlayerByPlayerId() {
        //Arrange & Act
        Optional<Player> result = sut.findByPlayerId(testPlayer.id());

        //Assert
        assertTrue(result.isPresent());
        assertEquals(testPlayer.id(), result.get().id());
    }

    @Test
    void shouldReturnEmptyWhenPlayerNotFound() {
        //Arrange
        PlayerId nonExistentId = PlayerId.generate();

        //Act
        Optional<Player> result = sut.findByPlayerId(nonExistentId);

        //Assert
        assertFalse(result.isPresent());
    }

    @Test
    void shouldSavePlayer() {
        //Arrange
        String newAuthId = UUID.randomUUID().toString();
        Player newPlayer = Player.create(new Username("NewUser"), new Email("new@example.com"));

        //Act
        Player saved = sut.savePlayer(newPlayer, newAuthId);

        //Assert
        assertNotNull(saved.id());
        assertEquals(newPlayer.username(), saved.username());
    }

    @Test
    void shouldFindAllPlayers() {
        //Arrange
        String auth2 = UUID.randomUUID().toString();
        Player player2 = Player.create(new Username("User2"), new Email("user2@example.com"));
        sut.savePlayer(player2, auth2);

        //Act
        List<Player> result = sut.findAllPlayers();

        //Assert
        assertEquals(2, result.size());
    }

    @Test
    void shouldUpdatePlayerFavoriteGames() {
        //Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        Optional<Player> foundPlayer = sut.findByPlayerId(testPlayer.id());
        assertTrue(foundPlayer.isPresent());
        foundPlayer.get().addFavoriteGame(gameId);

        //Act
        sut.updatePlayer(foundPlayer.get());

        //Assert
        Optional<Player> updated = sut.findByPlayerId(testPlayer.id());
        assertTrue(updated.isPresent());
        assertTrue(updated.get().favoriteGames().contains(gameId));
    }

    @Test
    void shouldCheckIfPlayerExists() {
        //Arrange & Act
        boolean exists = sut.existsPlayerWithId(testPlayer.id());

        //Assert
        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenPlayerNotExists() {
        //Arrange
        PlayerId nonExistentId = PlayerId.generate();

        //Act
        boolean exists = sut.existsPlayerWithId(nonExistentId);

        //Assert
        assertFalse(exists);
    }
}