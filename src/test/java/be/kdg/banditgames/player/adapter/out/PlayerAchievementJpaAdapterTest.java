package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementJpaAdapter;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementEntity;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementEntityMapper;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementRepository;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PlayerAchievementJpaAdapterTest {

    private PlayerAchievementRepository jpaRepo;
    private PlayerAchievementEntityMapper mapper;
    private PlayerAchievementJpaAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepo = mock(PlayerAchievementRepository.class);
        mapper = mock(PlayerAchievementEntityMapper.class);
        adapter = new PlayerAchievementJpaAdapter(jpaRepo, mapper);
    }

    @Test
    void findByPlayerIdAndAchievementIdShouldReturnMappedDomainObjectWhenExists() {
        // Arrange
        UUID playerIdValue = UUID.randomUUID();
        String achievementId = "achv-123";
        PlayerId playerId = new PlayerId(playerIdValue);

        PlayerAchievementEntity entity = new PlayerAchievementEntity();
        PlayerAchievementProgress progress = PlayerAchievementProgress.reconstitute(
                UUID.randomUUID(),
                playerId,
                achievementId,
                true,
                LocalDateTime.now()
        );

        when(jpaRepo.findByPlayerIdAndAchievementId(playerIdValue, achievementId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(progress);

        // Act
        Optional<PlayerAchievementProgress> result = adapter.findByPlayerIdAndAchievementId(playerId, achievementId);

        // Assert
        assertThat(result).isPresent().contains(progress);
    }

    @Test
    void findByPlayerIdAndAchievementIdShouldReturnEmptyWhenNotExists() {
        // Arrange
        UUID playerIdValue = UUID.randomUUID();
        String achievementId = "achv-456";
        PlayerId playerId = new PlayerId(playerIdValue);

        when(jpaRepo.findByPlayerIdAndAchievementId(playerIdValue, achievementId)).thenReturn(Optional.empty());

        // Act
        Optional<PlayerAchievementProgress> result = adapter.findByPlayerIdAndAchievementId(playerId, achievementId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void saveShouldPersistAndReturnDomainObject() {
        // Arrange
        PlayerAchievementProgress progress = PlayerAchievementProgress.reconstitute(
                UUID.randomUUID(),
                new PlayerId(UUID.randomUUID()),
                "achv-789",
                false,
                null
        );
        PlayerAchievementEntity entity = new PlayerAchievementEntity();
        PlayerAchievementProgress mappedProgress = progress;

        when(mapper.toEntity(progress)).thenReturn(entity);
        when(jpaRepo.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(mappedProgress);

        // Act
        PlayerAchievementProgress result = adapter.save(progress);

        // Assert
        assertThat(result).isEqualTo(mappedProgress);
        verify(jpaRepo, times(1)).save(entity);
    }

    @Test
    void findByPlayerIdShouldReturnMappedList() {
        // Arrange
        UUID playerIdValue = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerIdValue);

        PlayerAchievementEntity entity1 = new PlayerAchievementEntity();
        PlayerAchievementEntity entity2 = new PlayerAchievementEntity();

        PlayerAchievementProgress progress1 = PlayerAchievementProgress.reconstitute(UUID.randomUUID(), playerId, "achv-1", true, LocalDateTime.now());
        PlayerAchievementProgress progress2 = PlayerAchievementProgress.reconstitute(UUID.randomUUID(), playerId, "achv-2", false, null);

        when(jpaRepo.findByPlayerId(playerIdValue)).thenReturn(List.of(entity1, entity2));
        when(mapper.toDomain(entity1)).thenReturn(progress1);
        when(mapper.toDomain(entity2)).thenReturn(progress2);

        // Act
        List<PlayerAchievementProgress> result = adapter.findByPlayerId(playerId);

        // Assert
        assertThat(result).containsExactly(progress1, progress2);
    }
}