package be.kdg.banditgames.gamesession.adapter.out.gameRules;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GameRulesJpaRepository extends JpaRepository<GameRulesEntity, UUID> {}