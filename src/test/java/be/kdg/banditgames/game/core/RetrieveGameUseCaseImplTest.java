package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetrieveGameUseCaseImplTest {

    @Mock
    private LoadGamePort loadGamePort;

    @InjectMocks
    private RetrieveGameUseCaseImpl sut;

    @Test
    void shouldGetAllGames() {
        //Arrange
        Game game1 = Game.create(new OwnerId(UUID.randomUUID()), "Chess", "https://example.com/chess", null, null, null, 2);
        Game game2 = Game.create(new OwnerId(UUID.randomUUID()), "Poker", "https://example.com/poker", null, null, null, 8);
        List<Game> expectedGames = List.of(game1, game2);

        when(loadGamePort.findAll()).thenReturn(expectedGames);

        //Act
        List<Game> result = sut.getAllGames();

        //Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Chess", result.get(0).name());
        assertEquals("Poker", result.get(1).name());
        verify(loadGamePort, times(1)).findAll();
    }

    @Test
    void shouldGetEmptyListWhenNoGames() {
        //Arrange
        when(loadGamePort.findAll()).thenReturn(List.of());

        //Act
        List<Game> result = sut.getAllGames();

        //Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(loadGamePort, times(1)).findAll();
    }

    @Test
    void shouldGetGameById() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        Game expectedGame = Game.retrieve(
                new GameId(gameId),
                new OwnerId(UUID.randomUUID()),
                "Chess",
                "https://example.com/chess",
                null,
                null,
                null,
                2,
                true
        );

        when(loadGamePort.findById(gameId)).thenReturn(Optional.of(expectedGame));

        //Act
        Optional<Game> result = sut.getGameById(gameId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals("Chess", result.get().name());
        assertEquals(gameId, UUID.fromString(result.get().id().toString()));
        verify(loadGamePort, times(1)).findById(gameId);
    }

    @Test
    void shouldReturnEmptyWhenGameNotFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        when(loadGamePort.findById(gameId)).thenReturn(Optional.empty());

        //Act
        Optional<Game> result = sut.getGameById(gameId);

        //Assert
        assertTrue(result.isEmpty());
        verify(loadGamePort, times(1)).findById(gameId);
    }
}