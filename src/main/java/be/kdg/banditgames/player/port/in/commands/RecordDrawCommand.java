package be.kdg.banditgames.player.port.in.commands;

import java.util.UUID;

public record RecordDrawCommand(UUID playerId, String gameId) {}
