package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.game.GameJpaEntity;
import be.kdg.banditgames.game.adapter.out.game.GameEntityMapper;
import be.kdg.banditgames.game.adapter.out.game.GameJpaAdapter;
import be.kdg.banditgames.game.adapter.out.game.GameJpaRepository;
import be.kdg.banditgames.game.domain.Game;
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
    private GameJpaRepository gameJpaRepository;

    @Mock
    private GameEntityMapper gameEntityMapper;

    @Test
    void loadAllAvailableGamesMapsEntitiesToDomain() {
        // Arrange
        var e1 = new GameJpaEntity();
        var id1 = UUID.randomUUID();
        e1.setId(id1);
        e1.setMaxPlayers(2);
        e1.setDescription("d1");
        e1.setAvailable(true);

        when(gameJpaRepository.findByIsAvailableTrue()).thenReturn(List.of(e1));
        var domain = Game.create(new GameId(id1), 2, "d1", true);
        when(gameEntityMapper.toDomain(e1)).thenReturn(domain);

        var adapter = new GameJpaAdapter(gameJpaRepository, gameEntityMapper);

        // Act
        var result = adapter.loadAllAvailableGames();

        // Assert
        assertThat(result).containsExactly(domain);
        verify(gameJpaRepository).findByIsAvailableTrue();
    }

    @Test
    void loadByIdReturnsEmptyWhenMissing() {
        // Arrange
        var id = new GameId(UUID.randomUUID());
        when(gameJpaRepository.findById(id.value())).thenReturn(Optional.empty());

        var adapter = new GameJpaAdapter(gameJpaRepository, gameEntityMapper);

        // Act
        Optional<Game> result = adapter.loadById(id);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void savePersistsAndReturnsDomain() {
        // Arrange
        var domain = Game.create(new GameId(UUID.randomUUID()), 3, "desc", true);
        var entity = new GameJpaEntity();
        entity.setId(domain.id().value());
        entity.setMaxPlayers(domain.maxPlayers());
        entity.setDescription(domain.description());
        entity.setAvailable(domain.isAvailable());

        when(gameEntityMapper.toEntity(domain)).thenReturn(entity);
        when(gameJpaRepository.save(entity)).thenReturn(entity);
        when(gameEntityMapper.toDomain(entity)).thenReturn(domain);

        var adapter = new GameJpaAdapter(gameJpaRepository, gameEntityMapper);

        // Act
        Game saved = adapter.save(domain);

        // Assert
        assertThat(saved).isEqualTo(domain);
        verify(gameJpaRepository).save(entity);
    }

    @Test
    void existsByIdDelegatesToRepository() {
        // Arrange
        var id = new GameId(UUID.randomUUID());
        when(gameJpaRepository.existsById(id.value())).thenReturn(true);

        var adapter = new GameJpaAdapter(gameJpaRepository, gameEntityMapper);

        // Act
        boolean exists = adapter.existsById(id);

        // Assert
        assertThat(exists).isTrue();
        verify(gameJpaRepository).existsById(id.value());
    }
}
