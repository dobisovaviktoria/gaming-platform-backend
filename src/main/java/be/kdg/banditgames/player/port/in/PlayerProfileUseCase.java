package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.PlayerWithStatus;
import be.kdg.banditgames.player.port.in.commands.GetCurrentUserCommand;

import java.util.List;

public interface PlayerProfileUseCase {
    Player currentPlayer(GetCurrentUserCommand command);
    List<Player> playerFriends(PlayerId playerId);
    List<Friendship> playerFriendships(PlayerId playerId);
    List<Player> allPlayers();
    List<Friendship> pendingFriendRequests(PlayerId playerId);
    Player playerProfile(PlayerId playerId);
    List<PlayerWithStatus> allPlayersWithStatus(PlayerId observerId);
}
