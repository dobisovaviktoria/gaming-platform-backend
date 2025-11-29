package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.game.port.out.AchievementEventPublisherPort;
import be.kdg.banditgames.game.port.out.AchievementRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AchievementEvaluator implements EvaluateAchievementsUseCase {
    private static final Logger log = LoggerFactory.getLogger(AchievementEvaluator.class);

    private final AchievementEventPublisherPort publisher;
    private final AchievementRepositoryPort repository;

    public AchievementEvaluator(AchievementEventPublisherPort publisher,  AchievementRepositoryPort repository) {
        this.publisher = publisher;
        this.repository = repository;
    }

    public void evaluateAchievements(UUID playerId, String gameId, PlayerGameStats stats) {
        List<Achievement> achievements = repository.findByGameId(gameId);

        log.debug("Evaluating {} achievements for player {} in game {}", achievements.size(), playerId, gameId);

        achievements.stream()
                .filter(achievement -> achievement.meetsCriteria(stats))
                .forEach(achievement -> {
                    log.info("Achievement unlocked: {} for player {}", achievement.name(), playerId);
                    publisher.publishAchievementUnlocked(playerId, achievement.id(), gameId);
                });
    }
}