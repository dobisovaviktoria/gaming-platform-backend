package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerAchievementRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementUnlockedEventListenerTest {

    @Mock
    private PlayerAchievementRepositoryPort playerAchievementRepo;

    @InjectMocks
    private AchievementUnlockedEventListener listener;

    @Test
    void handleShouldCreateAndUnlockProgressWhenNotExists() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        String gameId = "game-123";

        AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                playerId, achievementId, gameId
        );

        when(playerAchievementRepo.findByPlayerIdAndAchievementId(any(), any()))
                .thenReturn(Optional.empty());
        when(playerAchievementRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        listener.handle(event);

        // Assert
        verify(playerAchievementRepo).save(argThat(progress ->
                progress.isUnlocked() &&
                        progress.getPlayerId().value().equals(playerId) &&
                        progress.getAchievementId().equals(achievementId.toString())
        ));
    }

    @Test
    void handleShouldUnlockExistingProgressWhenNotYetUnlocked() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        String gameId = "game-123";

        AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                playerId, achievementId, gameId
        );

        PlayerAchievementProgress existingProgress = PlayerAchievementProgress.newProgress(
                new PlayerId(playerId), achievementId.toString()
        );

        when(playerAchievementRepo.findByPlayerIdAndAchievementId(any(), any()))
                .thenReturn(Optional.of(existingProgress));
        when(playerAchievementRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        listener.handle(event);

        // Assert
        verify(playerAchievementRepo).save(argThat(progress -> progress.isUnlocked()));
    }

    @Test
    void handleShouldNotSaveWhenAlreadyUnlocked() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        String gameId = "game-123";

        AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                playerId, achievementId, gameId
        );

        PlayerAchievementProgress unlockedProgress = PlayerAchievementProgress.newProgress(
                new PlayerId(playerId), achievementId.toString()
        );
        unlockedProgress.unlock();

        when(playerAchievementRepo.findByPlayerIdAndAchievementId(any(), any()))
                .thenReturn(Optional.of(unlockedProgress));

        // Act
        listener.handle(event);

        // Assert
        verify(playerAchievementRepo, never()).save(any());
    }
}
