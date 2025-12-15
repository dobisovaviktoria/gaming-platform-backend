package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.in.commands.EvaluateAchievementsCommand;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import be.kdg.banditgames.game.port.out.PublishAchievementUnlockedPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
class EvaluateAchievementsService implements EvaluateAchievementsUseCase {

    private static final Logger log = LoggerFactory.getLogger(EvaluateAchievementsService.class);

    private final LoadAchievementPort loadAchievementPort;
    private final PublishAchievementUnlockedPort publishAchievementUnlockedPort;

    EvaluateAchievementsService(
            LoadAchievementPort loadAchievementPort,
            PublishAchievementUnlockedPort publishAchievementUnlockedPort
    ) {
        this.loadAchievementPort = loadAchievementPort;
        this.publishAchievementUnlockedPort = publishAchievementUnlockedPort;
    }

    @Override
    public void evaluateAchievements(EvaluateAchievementsCommand command) {
        List<Achievement> achievements = loadAchievementPort.findByGameId(command.gameId());

        log.debug("Evaluating {} achievements for player {} in game {}",
                achievements.size(), command.playerId(), command.gameId());

        achievements.stream()
                .filter(achievement -> achievement.meetsCriteria(command.playerStats()))
                .forEach(achievement -> {
                    log.info("Achievement unlocked: {} for player {}",
                            achievement.name(), command.playerId());
                    publishAchievementUnlockedPort.publishAchievementUnlocked(
                            command.playerId(),
                            achievement.id(),
                            command.gameId()
                    );
                });
    }
}