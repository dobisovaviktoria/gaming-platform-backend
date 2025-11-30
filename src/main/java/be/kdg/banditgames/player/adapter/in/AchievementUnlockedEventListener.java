package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerAchievementRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AchievementUnlockedEventListener {
    private static final Logger log = LoggerFactory.getLogger(AchievementUnlockedEventListener.class);

    private final PlayerAchievementRepositoryPort playerAchievementRepo;

    public AchievementUnlockedEventListener(PlayerAchievementRepositoryPort playerAchievementRepo) {
        this.playerAchievementRepo = playerAchievementRepo;
    }

    @EventListener
    @Transactional
    public void handle(AchievementUnlockedEvent event) {
        log.info("Processing achievement unlock for player {} - achievement {}",
                event.playerId(), event.achievementId());

        var progress = playerAchievementRepo
                .findByPlayerIdAndAchievementId(
                        new PlayerId(event.playerId()),
                        event.achievementId().toString()
                )
                .orElseGet(() ->
                        PlayerAchievementProgress.newProgress(
                                new PlayerId(event.playerId()),
                                event.achievementId().toString()
                        )
                );

        if (!progress.isUnlocked()) {
            progress.unlock();
            playerAchievementRepo.save(progress);
            log.info("Achievement {} unlocked for player {}", event.achievementId(), event.playerId());
        } else {
            log.debug("Achievement {} already unlocked for player {}", event.achievementId(), event.playerId());
        }
    }
}
