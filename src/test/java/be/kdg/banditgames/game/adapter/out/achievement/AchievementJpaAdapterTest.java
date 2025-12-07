package be.kdg.banditgames.game.adapter.out.achievement;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueobject.GameId;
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
class AchievementJpaAdapterTest {

    @Mock
    private AchievementJpaRepository repository;

    @Mock
    private AchievementEntityMapper mapper;

    @InjectMocks
    private AchievementJpaAdapter sut;

    @Test
    void shouldFindAchievementsByGameId() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        AchievementJpaEntity entity = new AchievementJpaEntity(
                UUID.randomUUID(),
                gameId,
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        Achievement achievement = Achievement.create(
                entity.getId(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        when(repository.findByGameId(gameId)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(achievement);

        //Act
        List<Achievement> result = sut.findByGameId(gameId);

        //Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Winner", result.get(0).name());
        verify(repository, times(1)).findByGameId(gameId);
        verify(mapper, times(1)).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyListWhenNoAchievementsFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        when(repository.findByGameId(gameId)).thenReturn(List.of());

        //Act
        List<Achievement> result = sut.findByGameId(gameId);

        //Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, times(1)).findByGameId(gameId);
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void shouldFindAchievementById() {
        //Arrange
        UUID achievementId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        AchievementJpaEntity entity = new AchievementJpaEntity(
                achievementId,
                gameId,
                "Master",
                "Win 10 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":10}"
        );

        Achievement achievement = Achievement.create(
                achievementId,
                new GameId(gameId),
                "Master",
                "Win 10 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":10}"
        );

        when(repository.findById(achievementId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(achievement);

        //Act
        Optional<Achievement> result = sut.findById(achievementId);

        //Assert
        assertTrue(result.isPresent());
        assertEquals("Master", result.get().name());
        verify(repository, times(1)).findById(achievementId);
        verify(mapper, times(1)).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenAchievementNotFound() {
        //Arrange
        UUID achievementId = UUID.randomUUID();
        when(repository.findById(achievementId)).thenReturn(Optional.empty());

        //Act
        Optional<Achievement> result = sut.findById(achievementId);

        //Assert
        assertTrue(result.isEmpty());
        verify(repository, times(1)).findById(achievementId);
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void shouldSaveAchievement() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        Achievement achievement = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        AchievementJpaEntity entity = new AchievementJpaEntity(
                achievement.id(),
                gameId,
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        when(mapper.toEntity(achievement)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(achievement);

        //Act
        Achievement result = sut.save(achievement);

        //Assert
        assertNotNull(result);
        assertEquals("Winner", result.name());
        verify(mapper, times(1)).toEntity(achievement);
        verify(repository, times(1)).save(entity);
        verify(mapper, times(1)).toDomain(entity);
    }
}