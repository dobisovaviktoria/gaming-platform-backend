package be.kdg.banditgames.game.adapter.out.event;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementEventPublisherTest {

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AchievementEventPublisher sut;

    @Test
    void shouldPublishAchievementUnlockedEvent() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        ArgumentCaptor<AchievementUnlockedEvent> eventCaptor = ArgumentCaptor.forClass(AchievementUnlockedEvent.class);

        //Act
        sut.publishAchievementUnlocked(playerId, achievementId, gameId);

        //Assert
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
        AchievementUnlockedEvent capturedEvent = eventCaptor.getValue();
        assertEquals(playerId, capturedEvent.playerId());
        assertEquals(achievementId, capturedEvent.achievementId());
        assertEquals(gameId, capturedEvent.gameId());
    }

    @Test
    void shouldPublishMultipleEvents() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId1 = UUID.randomUUID();
        UUID achievementId2 = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        //Act
        sut.publishAchievementUnlocked(playerId, achievementId1, gameId);
        sut.publishAchievementUnlocked(playerId, achievementId2, gameId);

        //Assert
        verify(eventPublisher, times(2)).publishEvent(any(AchievementUnlockedEvent.class));
    }
}