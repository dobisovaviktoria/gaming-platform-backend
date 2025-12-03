package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.PlayerGameStats;

public interface SavePlayerStatsPort {
    PlayerGameStats save(PlayerGameStats playerGameStats);
}