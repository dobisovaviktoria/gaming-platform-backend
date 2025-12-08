package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.player.port.in.PlayerAchievementUseCase;
import be.kdg.banditgames.player.port.in.commands.UnlockAchievementCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
public class AchievementUnlockedEventListener {
    private static final Logger log = LoggerFactory.getLogger(AchievementUnlockedEventListener.class);

    private final PlayerAchievementUseCase achievementsUseCase;

    public AchievementUnlockedEventListener(PlayerAchievementUseCase achievementsUseCase) {
        this.achievementsUseCase = achievementsUseCase;
    }

    @EventListener
    public void handle(AchievementUnlockedEvent event) {
        log.info("Processing achievement unlock for player {} - achievement {}",
                event.playerId(), event.achievementId());

        try {
            UnlockAchievementCommand command = new UnlockAchievementCommand(event.playerId(), event.achievementId());
            achievementsUseCase.unlockAchievement(command);
            log.info("Achievement {} unlocked for player {}", event.achievementId(), event.playerId());
        } catch (IllegalArgumentException e) {
            log.warn("Failed to unlock achievement {} for player {}: {}",
                    event.achievementId(), event.playerId(), e.getMessage());
        }
    }
}
