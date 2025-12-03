package be.kdg.banditgames.player.adapter.out.playerAchievement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerAchievementRepository extends JpaRepository<PlayerAchievementEntity, UUID> {
    Optional<PlayerAchievementEntity> findByPlayerIdAndAchievementId(UUID playerId, String achievementId);
    List<PlayerAchievementEntity> findByPlayerId(UUID playerId);
    List<PlayerAchievementEntity> findByPlayerIdAndUnlockedTrue(UUID playerId);
}
