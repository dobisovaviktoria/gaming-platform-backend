package be.kdg.banditgames.player.adapter.in.response;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerWithStatus;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PlayerDTOMapper {

    public PlayerProfileResponse toProfileResponse(Player player) {
        return new PlayerProfileResponse(
                player.id().toString(),
                player.username().value(),
                player.email().value(),
                player.favoriteGames().stream().map(GameId::toString).collect(Collectors.toList())
        );
    }

    public PlayerBasicInfoResponse toBasicResponse(Player player) {
        return new PlayerBasicInfoResponse(
                player.id().toString(),
                player.username().value()
        );
    }

    // Handles the Logic Result -> Web DTO mapping
    public PlayerSearchResponse toSearchResponse(PlayerWithStatus result) {
        return new PlayerSearchResponse(
                result.player().id().toString(),
                result.player().username().value(),
                result.isConnected()
        );
    }

    public FriendshipResponse toFriendshipResponse(Friendship friendship) {
        return new FriendshipResponse(
                friendship.id().toString(),
                friendship.requesterId().toString(),
                friendship.recipientId().toString(),
                friendship.status().name()
        );
    }

    public FriendRequestResponse toRequestResponse(Friendship friendship, Player requester) {
        return new FriendRequestResponse(
                friendship.id().toString(),
                requester.id().toString(),
                requester.username().value(),
                friendship.createdAt().toString()
        );
    }
}
