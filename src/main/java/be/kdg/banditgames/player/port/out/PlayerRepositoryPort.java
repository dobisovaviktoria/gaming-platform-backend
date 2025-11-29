package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface PlayerRepositoryPort {
    Optional<Player> loadByAuthId(String authId);
    Optional<Player> loadByPlayerId(PlayerId playerId);
    Player savePlayer(Player player, String authId);
    List<Player> findAllPlayers();
    boolean existsPlayerWithId(PlayerId playerId);

    // Friendship methods
    Optional<Friendship> findFriendshipById(FriendshipId friendshipId);
    Optional<Friendship> findExistingFriendship(PlayerId playerId1, PlayerId playerId2);
    List<Friendship> findAcceptedFriendshipsForPlayer(PlayerId playerId);
    List<Friendship> findPendingFriendRequestsForPlayer(PlayerId playerId);
    List<Friendship> findFriendshipsInvolvingPlayer(PlayerId playerId);
    Friendship saveFriendship(Friendship friendship);

    void updatePlayer(Player player);
}
