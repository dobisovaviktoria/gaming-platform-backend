package be.kdg.banditgames.game.adapter.out.game;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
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
class GameJpaAdapterTest {

    @Mock
    private GameJpaRepository gameRepository;

    @Mock
    private GameEntityMapper mapper;

    @InjectMocks
    private GameJpaAdapter sut;

    @Test
    void shouldFindAllGames() {
        //Arrange
        GameJpaEntity entity1 = new GameJpaEntity(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Chess",
                "https://example.com/chess",
                "chess.png",
                "Classic game",
                "Standard rules",
                2,
                true
        );

        Game game1 = Game.create(
                new OwnerId(entity1.getOwner()),
                "Chess",
                "https://example.com/chess",
                "chess.png",
                "Classic game",
                "Standard rules",
                2
        );

        when(gameRepository.findAll()).thenReturn(List.of(entity1));
        when(mapper.toDomain(entity1)).thenReturn(game1);

        //Act
        List<Game> result = sut.findAll();

        //Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Chess", result.getFirst().name());
        verify(gameRepository, times(1)).findAll();
        verify(mapper, times(1)).toDomain(entity1);
    }

    @Test
    void shouldFindGameById() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        GameJpaEntity entity = new GameJpaEntity(
                gameId,
                UUID.randomUUID(),
                "Poker",
                "https://example.com/poker",
                "poker.png",
                "Card game",
                "Texas rules",
                8,
                true
        );

        Game game = Game.retrieve(
                new GameId(gameId),
                new OwnerId(entity.getOwner()),
                "Poker",
                "https://example.com/poker",
                "poker.png",
                "Card game",
                "Texas rules",
                8,
                true
        );

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(game);

        //Act
        Optional<Game> result = sut.findById(gameId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals("Poker", result.get().name());
        verify(gameRepository, times(1)).findById(gameId);
        verify(mapper, times(1)).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenGameNotFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        //Act
        Optional<Game> result = sut.findById(gameId);

        //Assert
        assertTrue(result.isEmpty());
        verify(gameRepository, times(1)).findById(gameId);
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void shouldCheckIfGameExistsById() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        when(gameRepository.existsById(gameId)).thenReturn(true);

        //Act
        boolean result = sut.existsById(gameId);

        //Assert
        assertTrue(result);
        verify(gameRepository, times(1)).existsById(gameId);
    }

    @Test
    void shouldReturnFalseWhenGameDoesNotExist() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        when(gameRepository.existsById(gameId)).thenReturn(false);

        //Act
        boolean result = sut.existsById(gameId);

        //Assert
        assertFalse(result);
        verify(gameRepository, times(1)).existsById(gameId);
    }

    @Test
    void shouldSaveGame() {
        //Arrange
        Game game = Game.create(
                new OwnerId(UUID.randomUUID()),
                "Chess",
                "https://example.com/chess",
                null, null, null, 2
        );

        GameJpaEntity entity = new GameJpaEntity(
                UUID.fromString(game.id().toString()),
                UUID.fromString(game.owner().toString()),
                "Chess",
                "https://example.com/chess",
                null,
                null,
                null,
                2,
                true
        );

        when(mapper.toEntity(game)).thenReturn(entity);
        when(gameRepository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(game);

        //Act
        Game result = sut.save(game);

        //Assert
        assertNotNull(result);
        assertEquals("Chess", result.name());
        verify(mapper, times(1)).toEntity(game);
        verify(gameRepository, times(1)).save(entity);
        verify(mapper, times(1)).toDomain(entity);
    }
}