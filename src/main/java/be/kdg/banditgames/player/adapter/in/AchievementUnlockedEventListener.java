package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.event.AchievementUnlockedEvent;
import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerAchievementRepositoryPort;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class AchievementUnlockedEventListener {

    private final PlayerAchievementRepositoryPort playerAchievementRepo;

    public AchievementUnlockedEventListener(PlayerAchievementRepositoryPort playerAchievementRepo) {
        this.playerAchievementRepo = playerAchievementRepo;
    }

    @EventListener
    public void handle(AchievementUnlockedEvent event) {

        var progress = playerAchievementRepo
                .findByPlayerIdAndAchievementId(
                        new PlayerId(event.playerId()),
                        event.achievementId().toString()
                )
                .orElseGet(() ->
                        PlayerAchievementProgress
                                .newProgress(
                                        new PlayerId(event.playerId()),
                                        event.achievementId().toString()
                                )
                );

        progress.unlock();

        playerAchievementRepo.save(progress);
    }
}
