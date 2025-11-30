package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GameSessionCompletedEventListener {
    private static final Logger log = LoggerFactory.getLogger(GameSessionCompletedEventListener.class);

    private final PlayerStatsRepositoryPort statsRepo;
    private final EvaluateAchievementsUseCase evaluateAchievements;

    public GameSessionCompletedEventListener(PlayerStatsRepositoryPort statsRepo,
                                             EvaluateAchievementsUseCase evaluateAchievements) {
        this.statsRepo = statsRepo;
        this.evaluateAchievements = evaluateAchievements;
    }

    @EventListener
    @Transactional
    public void handle(GameSessionCompletedEvent event) {
        log.info("Processing game completion for player {} in game {}",
                event.winnerId(), event.gameId());

        // Get current stats
        PlayerGameStats currentStats = statsRepo.getStats(event.winnerId(), event.gameId());

        // Update with new win
        int score = (Integer) event.winnerStats().get("score");
        int kills = (Integer) event.winnerStats().get("kills");
        boolean isPerfect = (Boolean) event.winnerStats().get("isPerfect");

        PlayerGameStats updatedStats = currentStats.withWin(score, kills, isPerfect);
        statsRepo.saveStats(event.winnerId(), event.gameId(), updatedStats);

        // Trigger achievement evaluation
        evaluateAchievements.evaluateAchievements(event.winnerId(), event.gameId(), updatedStats);
    }
}
