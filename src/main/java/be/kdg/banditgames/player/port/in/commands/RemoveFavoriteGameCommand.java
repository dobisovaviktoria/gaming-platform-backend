package be.kdg.banditgames.player.port.in.commands;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public record RemoveFavoriteGameCommand(PlayerId playerId, GameId gameId) {}
