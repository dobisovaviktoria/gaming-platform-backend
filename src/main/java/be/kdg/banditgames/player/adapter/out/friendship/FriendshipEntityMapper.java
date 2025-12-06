package be.kdg.banditgames.player.adapter.out.friendship;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.springframework.stereotype.Component;

@Component
public class FriendshipEntityMapper {

    public Friendship toDomain(FriendshipJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Friendship.retrievedRequest(
                new FriendshipId(entity.getId()),
                new PlayerId(entity.getRequesterId()),
                new PlayerId(entity.getRecipientId()),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public FriendshipJpaEntity toEntity(Friendship friendship) {
        if (friendship == null) {
            return null;
        }

        FriendshipJpaEntity entity = new FriendshipJpaEntity();
        entity.setId(friendship.id().value());
        entity.setRequesterId(friendship.requesterId().value());
        entity.setRecipientId(friendship.recipientId().value());
        entity.setStatus(friendship.status());
        entity.setCreatedAt(friendship.createdAt());
        entity.setUpdatedAt(friendship.updatedAt());

        return entity;
    }
}
