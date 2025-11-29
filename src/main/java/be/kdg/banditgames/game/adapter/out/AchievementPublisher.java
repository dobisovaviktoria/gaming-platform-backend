package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.game.port.out.AchievementEventPublisherPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AchievementPublisher implements AchievementEventPublisherPort {

    private final ApplicationEventPublisher publisher;

    public AchievementPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publishAchievementUnlocked(UUID playerId, UUID achievementId, String gameId) {
        publisher.publishEvent(new AchievementUnlockedEvent(playerId, achievementId, gameId));
    }
}