package be.kdg.banditgames.player.port.in.commands;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public record BlockPlayerCommand(PlayerId blockerId, PlayerId blockedId) {
}
