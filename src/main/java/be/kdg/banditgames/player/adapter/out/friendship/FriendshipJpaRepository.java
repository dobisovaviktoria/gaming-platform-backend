package be.kdg.banditgames.player.adapter.out.friendship;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, UUID> {
    List<FriendshipJpaEntity> findByRequesterId(UUID requesterId);
    List<FriendshipJpaEntity> findByRecipientId(UUID recipientId);
    List<FriendshipJpaEntity> findByRequesterIdOrRecipientId(UUID playerId1, UUID playerId2);
}
