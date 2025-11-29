package be.kdg.banditgames.player.port.in.query;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public record GetPlayerFriendsQuery(PlayerId playerId) {
}
