package be.kdg.banditgames.player.port.in;


import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.port.in.commands.*;

public interface FriendshipRequestUseCase {
    Friendship sendFriendRequest(SendFriendRequestCommand command);
    Friendship acceptFriendRequest(AcceptFriendRequestCommand command);
    Friendship rejectFriendRequest(RejectFriendRequestCommand command);
    Friendship blockPlayer(BlockPlayerCommand command);

}
