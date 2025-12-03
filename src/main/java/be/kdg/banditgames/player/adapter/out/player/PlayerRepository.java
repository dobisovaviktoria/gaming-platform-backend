package be.kdg.banditgames.player.adapter.out.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<PlayerEntity, UUID> {
    Optional<PlayerEntity> findByAuthId(String authId);
    boolean existsById(UUID id);
    List<PlayerEntity> findAll();
}
