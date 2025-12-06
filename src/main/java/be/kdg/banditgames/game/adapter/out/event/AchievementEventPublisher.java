package be.kdg.banditgames.game.adapter.out.event;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.game.port.out.PublishAchievementUnlockedPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AchievementEventPublisher implements PublishAchievementUnlockedPort {

    private final ApplicationEventPublisher eventPublisher;

    public AchievementEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publishAchievementUnlocked(UUID playerId, UUID achievementId, UUID gameId) {
        AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                playerId,
                achievementId,
                gameId
        );
        eventPublisher.publishEvent(event);
    }
}