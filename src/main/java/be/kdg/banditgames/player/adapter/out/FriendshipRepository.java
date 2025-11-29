package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<FriendshipEntity, UUID> {
    List<FriendshipEntity> findByRequesterId(UUID requesterId);
    List<FriendshipEntity> findByRecipientId(UUID recipientId);
    List<FriendshipEntity> findByRequesterIdOrRecipientId(UUID playerId1, UUID playerId2);



}
