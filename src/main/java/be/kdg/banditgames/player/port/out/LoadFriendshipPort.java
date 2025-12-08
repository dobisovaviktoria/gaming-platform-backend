package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LoadFriendshipPort {
    Optional<Friendship> findFriendshipById(FriendshipId friendshipId);
    Optional<Friendship> findExistingFriendship(PlayerId playerId1, PlayerId playerId2);
    List<Friendship> findAcceptedFriendshipsForPlayer(PlayerId playerId);
    List<Friendship> findPendingFriendRequestsForPlayer(PlayerId playerId);
    List<Friendship> findFriendshipsInvolvingPlayer(PlayerId playerId);
}
