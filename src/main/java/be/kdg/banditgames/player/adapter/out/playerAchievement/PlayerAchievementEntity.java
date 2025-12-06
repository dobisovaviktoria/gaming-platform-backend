package be.kdg.banditgames.player.adapter.out.playerAchievement;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "player_achievements",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "achievement_id"}))
public class PlayerAchievementEntity {

    @Id
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "achievement_id", nullable = false)
    private String achievementId;

    @Column(nullable = false)
    private boolean unlocked = false;

    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    protected PlayerAchievementEntity() {}

    public PlayerAchievementEntity(UUID id, UUID playerId, String achievementId,
                                   boolean unlocked, LocalDateTime unlockedAt) {
        this.id = id;
        this.playerId = playerId;
        this.achievementId = achievementId;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public String getAchievementId() {
        return achievementId;
    }

    public void setAchievementId(String achievementId) {
        this.achievementId = achievementId;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }
}
