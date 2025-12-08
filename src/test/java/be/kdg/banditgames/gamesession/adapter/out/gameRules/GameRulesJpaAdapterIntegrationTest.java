package be.kdg.banditgames.gamesession.adapter.out.gameRules;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.gamesession.domain.valueobject.GameRules;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Import(TestContainersConfig.class)
class GameRulesJpaAdapterIntegrationTest {

    @Autowired
    private GameRulesJpaAdapter sut;

    @Autowired
    private GameRulesJpaRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    void shouldGetGameRulesById() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        GameRulesEntity entity = new GameRulesEntity();
        entity.setGameId(gameId);
        entity.setMaxPlayers(4);
        repository.save(entity);

        //Act
        Optional<GameRules> result = sut.getByGameId(gameId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(gameId, result.get().gameId());
        assertEquals(4, result.get().maxPlayers());
    }

    @Test
    void shouldReturnEmptyWhenGameRulesNotFound() {
        //Arrange
        UUID nonExistentGameId = UUID.randomUUID();

        //Act
        Optional<GameRules> result = sut.getByGameId(nonExistentGameId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldGetCorrectMaxPlayers() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        GameRulesEntity entity = new GameRulesEntity();
        entity.setGameId(gameId);
        entity.setMaxPlayers(8);
        repository.save(entity);

        //Act
        Optional<GameRules> result = sut.getByGameId(gameId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(8, result.get().maxPlayers());
    }
}