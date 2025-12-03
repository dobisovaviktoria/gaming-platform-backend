package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.achievement.AchievementJpaAdapter;
import be.kdg.banditgames.game.adapter.out.achievement.AchievementJpaEntity;
import be.kdg.banditgames.game.adapter.out.achievement.AchievementEntityMapper;
import be.kdg.banditgames.game.adapter.out.achievement.AchievementJpaRepository;
import be.kdg.banditgames.game.domain.Achievement;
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
class AchievementJpaAdapterTest {

    @Mock
    private AchievementJpaRepository jpaRepo;

    @Mock
    private AchievementEntityMapper mapper;

    @Test
    void findByGameIdMapsAllEntitiesToDomain() {
        // Arrange
        var entity1 = new AchievementJpaEntity(UUID.randomUUID(), "g1", "A1", "d", "{\"type\":\"WINS_COUNT\",\"threshold\":1}");
        var entity2 = new AchievementJpaEntity(UUID.randomUUID(), "g1", "A2", "d2", "{\"type\":\"PERFECT_GAME\"}");
        when(jpaRepo.findByGameId("g1")).thenReturn(List.of(entity1, entity2));

        var a1 = Achievement.create(entity1.getId(), "g1", "A1", "d", "{\"type\":\"WINS_COUNT\",\"threshold\":1}");
        var a2 = Achievement.create(entity2.getId(), "g1", "A2", "d2", "{\"type\":\"PERFECT_GAME\"}");
        when(mapper.toDomain(entity1)).thenReturn(a1);
        when(mapper.toDomain(entity2)).thenReturn(a2);

        var adapter = new AchievementJpaAdapter(jpaRepo, mapper);

        // Act
        var results = adapter.findByGameId("g1");

        // Assert
        assertThat(results).containsExactly(a1, a2);
        verify(jpaRepo).findByGameId("g1");
    }

    @Test
    void findByIdReturnsEmptyWhenNotFound() {
        // Arrange
        var id = UUID.randomUUID();
        when(jpaRepo.findById(id)).thenReturn(Optional.empty());

        var adapter = new AchievementJpaAdapter(jpaRepo, mapper);

        // Act
        Optional<Achievement> result = adapter.findById(id);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void savePersistsAndReturnsDomain() {
        // Arrange
        var domain = Achievement.create(UUID.randomUUID(), "g9", "N", "D", "{\"type\":\"WINS_COUNT\",\"threshold\":3}");
        var entity = new AchievementJpaEntity(domain.id(), domain.gameId(), domain.name(), domain.description(), domain.criteria());
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(jpaRepo.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        var adapter = new AchievementJpaAdapter(jpaRepo, mapper);

        // Act
        Achievement saved = adapter.save(domain);

        // Assert
        assertThat(saved).isEqualTo(domain);
        verify(jpaRepo).save(entity);
    }
}
