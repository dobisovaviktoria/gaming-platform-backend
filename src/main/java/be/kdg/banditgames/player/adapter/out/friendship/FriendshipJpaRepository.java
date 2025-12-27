package be.kdg.banditgames.player.adapter.out.friendship;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, UUID> {
    List<FriendshipJpaEntity> findByRequesterId(UUID requesterId);
    List<FriendshipJpaEntity> findByRecipientId(UUID recipientId);
    @Query("SELECT f FROM FriendshipJpaEntity f WHERE (f.requesterId = :player1 AND f.recipientId = :player2) OR (f.requesterId = :player2 AND f.recipientId = :player1)")
    Optional<FriendshipJpaEntity> findFriendshipBetween(@Param("player1") UUID player1, @Param("player2") UUID player2);
}
