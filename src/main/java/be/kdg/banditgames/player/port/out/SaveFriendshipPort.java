package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.Friendship;

public interface SaveFriendshipPort {
    Friendship saveFriendship(Friendship friendship);
}
