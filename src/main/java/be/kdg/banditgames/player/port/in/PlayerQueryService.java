package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.PlayerWithStatus;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;

import java.util.List;

public interface PlayerQueryService {
    Player getCurrentPlayer(GetCurrentUserQuery query);
    List<Player> getPlayerFriends(GetPlayerFriendsQuery query);
    List<Friendship> getPlayerFriendships(PlayerId playerId);
    List<Player> getAllPlayers();
    List<Friendship> getPendingFriendRequests(PlayerId playerId);
    Player getPlayerProfile(PlayerId playerId);
    List<PlayerWithStatus> getAllPlayersWithStatus(PlayerId observerId);
}
