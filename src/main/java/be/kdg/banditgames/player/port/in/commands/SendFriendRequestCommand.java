package be.kdg.banditgames.player.port.in.commands;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public record SendFriendRequestCommand(PlayerId requesterId, PlayerId recipientId) {}
