package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.springframework.stereotype.Component;

@Component
public class PlayerAchievementEntityMapper {

    public PlayerAchievementProgress toDomain(PlayerAchievementEntity entity) {
        return PlayerAchievementProgress.reconstitute(
                entity.getId(),
                new PlayerId(entity.getPlayerId()),
                entity.getAchievementId(),
                entity.isUnlocked(),
                entity.getUnlockedAt()
        );
    }

    public PlayerAchievementEntity toEntity(PlayerAchievementProgress progress) {
        return new PlayerAchievementEntity(
                progress.getId(),
                progress.getPlayerId().value(),
                progress.getAchievementId(),
                progress.isUnlocked(),
                progress.getUnlockedAt()
        );
    }
}
