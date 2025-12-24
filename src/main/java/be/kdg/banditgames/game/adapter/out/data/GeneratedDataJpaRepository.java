package be.kdg.banditgames.game.adapter.out.data;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GeneratedDataJpaRepository extends JpaRepository<GeneratedDataEntity, UUID> {
}
