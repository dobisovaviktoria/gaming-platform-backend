package be.kdg.banditgames.player.port.in;


import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.port.in.commands.*;

public interface PlayerCommandService {
    Friendship sendFriendRequest(SendFriendRequestCommand command);
    Friendship acceptFriendRequest(AcceptFriendRequestCommand command);
    Friendship rejectFriendRequest(RejectFriendRequestCommand command);
    Friendship blockPlayer(BlockPlayerCommand command);
    void addFavoriteGame(AddFavoriteGameCommand command);
    void removeFavoriteGame(RemoveFavoriteGameCommand command);

}
