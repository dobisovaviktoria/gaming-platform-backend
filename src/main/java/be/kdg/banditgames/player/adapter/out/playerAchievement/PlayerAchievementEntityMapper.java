package be.kdg.banditgames.player.adapter.out.playerAchievement;

import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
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
                progress.id(),
                progress.playerId().value(),
                progress.achievementId(),
                progress.isUnlocked(),
                progress.unlockedAt()
        );
    }
}
