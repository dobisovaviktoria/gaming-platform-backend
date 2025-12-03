package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.adapter.out.event.AchievementPublisher;
import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AchievementPublisherTest {

    @Mock
    private ApplicationEventPublisher publisher;

    @Test
    void publishAchievementUnlockedPublishesEvent() {
        // Arrange
        var impl = new AchievementPublisher(publisher);

        var playerId = UUID.randomUUID();
        var achievementId = UUID.randomUUID();

        // Act
        impl.publishAchievementUnlocked(playerId, achievementId, "game-x");

        // Assert
        verify(publisher).publishEvent(new AchievementUnlockedEvent(playerId, achievementId, "game-x"));
    }
}