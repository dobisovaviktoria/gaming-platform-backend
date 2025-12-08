package be.kdg.banditgames.game.port.in.commands;

import be.kdg.banditgames.game.domain.exceptions.InvalidPlayerNumberException;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;

public record AddGameCommand(
        OwnerId owner,
        String name,
        String url,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
) {
    public AddGameCommand {
        if (owner == null) {
            throw new IllegalArgumentException("Game has to have an owner");
        }
        if (name == null) {
            throw new IllegalArgumentException("Game has to have a name");
        }
        if (url == null) {
            throw new IllegalArgumentException("Game has to have a url");
        }
        if (maxPlayers <= 0) {
            throw new InvalidPlayerNumberException("Game has to have a player");
        }
    }
}
