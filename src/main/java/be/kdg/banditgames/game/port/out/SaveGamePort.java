package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Game;

public interface SaveGamePort {
    Game save(Game game);
    void delete(Game game);
}
