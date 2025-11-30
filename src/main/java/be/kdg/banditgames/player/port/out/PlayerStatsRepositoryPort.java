package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;

import java.util.UUID;

public interface PlayerStatsRepositoryPort {
    PlayerGameStats getStats(UUID playerId, String gameId);
    void saveStats(UUID playerId, String gameId, PlayerGameStats stats);
}