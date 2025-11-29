package be.kdg.banditgames.player.port.in.commands;

import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public record AcceptFriendRequestCommand(FriendshipId friendshipId, PlayerId acceptingPlayerId) {
}
