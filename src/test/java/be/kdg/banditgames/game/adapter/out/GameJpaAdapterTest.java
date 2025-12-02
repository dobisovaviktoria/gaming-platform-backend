package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameJpaAdapterTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GameEntityMapper gameEntityMapper;

    @Test
    void findAllAvailableGamesMapsEntitiesToDomain() {
        // Arrange
        var e1 = new GameEntity();
        var id1 = UUID.randomUUID();
        e1.setId(id1);
        e1.setMaxPlayers(2);
        e1.setDescription("d1");
        e1.setAvailable(true);

        when(gameRepository.findByIsAvailableTrue()).thenReturn(List.of(e1));
        var domain = Game.crateGame(new GameId(id1), 2, "d1", true);
        when(gameEntityMapper.toDomain(e1)).thenReturn(domain);

        var adapter = new GameJpaAdapter(gameRepository, gameEntityMapper);

        // Act
        var result = adapter.findAllAvailableGames();

        // Assert
        assertThat(result).containsExactly(domain);
        verify(gameRepository).findByIsAvailableTrue();
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        // Arrange
        var id = new GameId(UUID.randomUUID());
        when(gameRepository.findById(id.value())).thenReturn(Optional.empty());

        var adapter = new GameJpaAdapter(gameRepository, gameEntityMapper);

        // Act
        Optional<Game> result = adapter.findById(id);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void savePersistsAndReturnsDomain() {
        // Arrange
        var domain = Game.crateGame(new GameId(UUID.randomUUID()), 3, "desc", true);
        var entity = new GameEntity();
        entity.setId(domain.getId().value());
        entity.setMaxPlayers(domain.getMaxPlayers());
        entity.setDescription(domain.getDescription());
        entity.setAvailable(domain.isAvailable());

        when(gameEntityMapper.toEntity(domain)).thenReturn(entity);
        when(gameRepository.save(entity)).thenReturn(entity);
        when(gameEntityMapper.toDomain(entity)).thenReturn(domain);

        var adapter = new GameJpaAdapter(gameRepository, gameEntityMapper);

        // Act
        Game saved = adapter.save(domain);

        // Assert
        assertThat(saved).isEqualTo(domain);
        verify(gameRepository).save(entity);
    }

    @Test
    void existsByIdDelegatesToRepository() {
        // Arrange
        var id = new GameId(UUID.randomUUID());
        when(gameRepository.existsById(id.value())).thenReturn(true);

        var adapter = new GameJpaAdapter(gameRepository, gameEntityMapper);

        // Act
        boolean exists = adapter.existsById(id);

        // Assert
        assertThat(exists).isTrue();
        verify(gameRepository).existsById(id.value());
    }
}
