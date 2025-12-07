package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementRepository;
import be.kdg.banditgames.player.port.in.PlayerAchievementUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class AchievementUnlockedEventListenerTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @MockitoSpyBean
    private PlayerAchievementUseCase achievementUseCase;

    @Autowired
    private PlayerAchievementRepository achievementRepository;

    @AfterEach
    void tearDown() {
        achievementRepository.deleteAll();
    }

    @Test
    void shouldHandleAchievementUnlockedEvent() throws InterruptedException {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                playerId, achievementId, gameId
        );

        //Act
        eventPublisher.publishEvent(event);
        Thread.sleep(100); // Give async processing time

        //Assert
        verify(achievementUseCase, timeout(1000).times(1))
                .unlockAchievement(any());
    }

    @Test
    void shouldHandleMultipleAchievementEvents() throws InterruptedException {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievement1 = UUID.randomUUID();
        UUID achievement2 = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        AchievementUnlockedEvent event1 = new AchievementUnlockedEvent(
                playerId, achievement1, gameId
        );
        AchievementUnlockedEvent event2 = new AchievementUnlockedEvent(
                playerId, achievement2, gameId
        );

        //Act
        eventPublisher.publishEvent(event1);
        eventPublisher.publishEvent(event2);
        Thread.sleep(100);

        //Assert
        verify(achievementUseCase, timeout(1000).times(2))
                .unlockAchievement(any());
    }

    @Test
    void shouldContinueProcessingAfterFailure() throws InterruptedException {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID invalidAchievementId = UUID.randomUUID();
        UUID validAchievementId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        doThrow(new IllegalArgumentException("Achievement not found"))
                .doNothing()
                .when(achievementUseCase).unlockAchievement(any());

        AchievementUnlockedEvent event1 = new AchievementUnlockedEvent(
                playerId, invalidAchievementId, gameId
        );
        AchievementUnlockedEvent event2 = new AchievementUnlockedEvent(
                playerId, validAchievementId, gameId
        );

        //Act
        eventPublisher.publishEvent(event1);
        eventPublisher.publishEvent(event2);
        Thread.sleep(100);

        //Assert
        verify(achievementUseCase, timeout(1000).times(2))
                .unlockAchievement(any());
    }

    @Test
    void shouldProcessEventsFromDifferentPlayers() throws InterruptedException {
        //Arrange
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        AchievementUnlockedEvent event1 = new AchievementUnlockedEvent(
                player1, achievementId, gameId
        );
        AchievementUnlockedEvent event2 = new AchievementUnlockedEvent(
                player2, achievementId, gameId
        );

        //Act
        eventPublisher.publishEvent(event1);
        eventPublisher.publishEvent(event2);
        Thread.sleep(100);

        //Assert
        verify(achievementUseCase, timeout(1000).times(2))
                .unlockAchievement(any());
    }
}