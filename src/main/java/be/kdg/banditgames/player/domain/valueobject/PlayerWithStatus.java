package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.Player;

public record PlayerWithStatus(
        Player player,
        boolean isConnected
) {}
