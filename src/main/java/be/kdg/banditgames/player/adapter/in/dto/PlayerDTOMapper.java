package be.kdg.banditgames.player.adapter.in.dto;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerWithStatus;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PlayerDTOMapper {

    public PlayerProfileResponse toProfileResponse(Player player) {
        return new PlayerProfileResponse(
                player.getId().toString(),
                player.getUsername().value(),
                player.getEmail().value(),
                player.getFavoriteGames().stream().map(GameId::toString).collect(Collectors.toList())
        );
    }

    public PlayerBasicInfoResponse toBasicResponse(Player player) {
        return new PlayerBasicInfoResponse(
                player.getId().toString(),
                player.getUsername().value()
        );
    }

    // Handles the Logic Result -> Web DTO mapping
    public PlayerSearchResponse toSearchResponse(PlayerWithStatus result) {
        return new PlayerSearchResponse(
                result.player().getId().toString(),
                result.player().getUsername().value(),
                result.isConnected()
        );
    }

    public FriendshipResponse toFriendshipResponse(Friendship friendship) {
        return new FriendshipResponse(
                friendship.getId().toString(),
                friendship.getRequesterId().toString(),
                friendship.getRecipientId().toString(),
                friendship.getStatus().name()
        );
    }

    public FriendRequestResponse toRequestResponse(Friendship friendship, Player requester) {
        return new FriendRequestResponse(
                friendship.getId().toString(),
                requester.getId().toString(),
                requester.getUsername().value(),
                friendship.getCreatedAt().toString()
        );
    }
}
