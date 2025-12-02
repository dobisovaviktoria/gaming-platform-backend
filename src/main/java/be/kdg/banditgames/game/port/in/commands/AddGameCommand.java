package be.kdg.banditgames.game.port.in.commands;

import be.kdg.banditgames.game.domain.valueObject.OwnerId;

public record AddGameCommand(
        OwnerId owner,
        String name,
        String url,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
) {
}
