package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.springframework.stereotype.Component;

@Component
public class FriendshipEntityMapper {

    public Friendship toDomain(FriendshipEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Friendship(
                new FriendshipId(entity.getId()),
                new PlayerId(entity.getRequesterId()),
                new PlayerId(entity.getRecipientId()),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public FriendshipEntity toEntity(Friendship friendship) {
        if (friendship == null) {
            return null;
        }

        FriendshipEntity entity = new FriendshipEntity();
        entity.setId(friendship.getId().value());
        entity.setRequesterId(friendship.getRequesterId().value());
        entity.setRecipientId(friendship.getRecipientId().value());
        entity.setStatus(friendship.getStatus());
        entity.setCreatedAt(friendship.getCreatedAt());
        entity.setUpdatedAt(friendship.getUpdatedAt());

        return entity;
    }
}
