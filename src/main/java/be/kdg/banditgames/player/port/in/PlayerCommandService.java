package be.kdg.banditgames.player.port.in;


import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.port.in.commands.AcceptFriendRequestCommand;
import be.kdg.banditgames.player.port.in.commands.BlockPlayerCommand;
import be.kdg.banditgames.player.port.in.commands.RejectFriendRequestCommand;
import be.kdg.banditgames.player.port.in.commands.SendFriendRequestCommand;

public interface PlayerCommandService {
    Friendship sendFriendRequest(SendFriendRequestCommand command);
    Friendship acceptFriendRequest(AcceptFriendRequestCommand command);
    Friendship rejectFriendRequest(RejectFriendRequestCommand command);
    Friendship blockPlayer(BlockPlayerCommand command);
}
