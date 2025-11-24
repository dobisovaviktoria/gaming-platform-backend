package be.kdg.banditgames.game.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AchievementRepository extends JpaRepository<AchievementEntity, UUID> {
}
