package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.model.Player;

public record PlayerWithStatus(
        Player player,
        boolean isConnected
) {}
