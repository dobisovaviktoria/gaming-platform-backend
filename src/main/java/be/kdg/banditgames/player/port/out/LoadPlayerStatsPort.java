package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.PlayerGameStats;

import java.util.List;
import java.util.UUID;

public interface LoadPlayerStatsPort {
    PlayerGameStats findStats(UUID playerId, String gameId);
    List<PlayerGameStats> findAllStats(UUID playerId);
}
