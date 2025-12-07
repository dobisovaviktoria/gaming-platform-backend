package be.kdg.banditgames.player.adapter.out.player;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerJpaRepository extends JpaRepository<PlayerJpaEntity, UUID> {
    boolean existsById(UUID id);

    @Query("SELECT DISTINCT p FROM PlayerJpaEntity p LEFT JOIN FETCH p.favoriteGameIds")
    List<PlayerJpaEntity> findAllWithFavourites();

    @Query("SELECT p FROM PlayerJpaEntity p LEFT JOIN FETCH p.favoriteGameIds WHERE p.id = :id")
    Optional<PlayerJpaEntity> findByIdWithFavorites(@Param("id") UUID id);

    @Query("SELECT p FROM PlayerJpaEntity p LEFT JOIN FETCH p.favoriteGameIds WHERE p.authId = :authId")
    Optional<PlayerJpaEntity> findByAuthIdWithFavorites(@Param("authId") String authId);
}