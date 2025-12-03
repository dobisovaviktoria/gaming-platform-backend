package be.kdg.banditgames.game.adapter.out.achievement;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AchievementEntityMapper {

    public Achievement toDomain(AchievementJpaEntity entity) {
        return Achievement.create(
                entity.getId(),
                GameId.fromString(entity.getGameId().toString()),
                entity.getName(),
                entity.getDescription(),
                entity.getCriteria()
        );
    }

    public AchievementJpaEntity toEntity(Achievement achievement) {
        return new AchievementJpaEntity(
                achievement.id(),
                UUID.fromString(achievement.gameId().toString()),
                achievement.name(),
                achievement.description(),
                achievement.criteria()
        );
    }
}
