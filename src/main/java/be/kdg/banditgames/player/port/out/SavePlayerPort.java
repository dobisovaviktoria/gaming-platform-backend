package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;

public interface SavePlayerPort {
    Player savePlayer(Player player, String authId);
    void updatePlayer(Player player);
}
