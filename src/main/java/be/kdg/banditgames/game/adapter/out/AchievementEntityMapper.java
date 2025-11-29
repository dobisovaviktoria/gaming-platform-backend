package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Achievement;
import org.springframework.stereotype.Component;

@Component
public class AchievementEntityMapper {
    public Achievement toDomain(AchievementEntity entity) {
        return Achievement.create(
                entity.getId(),
                entity.getGameId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCriteria()
        );
    }

    public AchievementEntity toEntity(Achievement achievement) {
        return new AchievementEntity(
                achievement.id(),
                achievement.gameId(),
                achievement.name(),
                achievement.description(),
                achievement.criteria()
        );
    }
}
