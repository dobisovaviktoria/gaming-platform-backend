package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.time.LocalDateTime;
import java.util.UUID;

public class PlayerAchievementProgress {
    private final UUID id;
    private final PlayerId playerId;
    private final String achievementId;
    private boolean unlocked;
    private LocalDateTime unlockedAt;

    private PlayerAchievementProgress(UUID id,
                                      PlayerId playerId,
                                      String achievementId,
                                      boolean unlocked,
                                      LocalDateTime unlockedAt) {
        this.id = id;
        this.playerId = playerId;
        this.achievementId = achievementId;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    public static PlayerAchievementProgress newProgress(PlayerId playerId, String achievementId) {
        return new PlayerAchievementProgress(
                UUID.randomUUID(),
                playerId,
                achievementId,
                false,
                null
        );
    }

    public static PlayerAchievementProgress reconstitute(UUID id, PlayerId playerId, String achievementId,
                                                         boolean unlocked, LocalDateTime unlockedAt) {
        return new PlayerAchievementProgress(id, playerId, achievementId, unlocked, unlockedAt);
    }

    public void unlock() {
        if (!unlocked) {
            this.unlocked = true;
            this.unlockedAt = LocalDateTime.now();
        }
    }

    public UUID id() {
        return id;
    }

    public PlayerId playerId() {
        return playerId;
    }

    public String achievementId() {
        return achievementId;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public LocalDateTime unlockedAt() {
        return unlockedAt;
    }
}
