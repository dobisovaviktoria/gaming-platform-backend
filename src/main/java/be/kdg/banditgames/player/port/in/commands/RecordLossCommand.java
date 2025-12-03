package be.kdg.banditgames.player.port.in.commands;

import java.util.UUID;

public record RecordLossCommand(UUID playerId, String gameId) {}
