package be.kdg.banditgames.player.adapter.out.playerStats;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PlayerStatsJpaAdapter implements SavePlayerStatsPort, LoadPlayerStatsPort {

    private final PlayerStatsRepository statsRepo;
    private final PlayerStatsEntityMapper mapper;

    public PlayerStatsJpaAdapter(PlayerStatsRepository statsRepo, PlayerStatsEntityMapper mapper) {
        this.statsRepo = statsRepo;
        this.mapper = mapper;
    }

    @Override
    public PlayerGameStats findStats(UUID playerId, String gameId) {
        return statsRepo.findByPlayerIdAndGameId(playerId, gameId)
                .map(mapper::toDomain)
                .orElse(PlayerGameStats.empty(PlayerId.fromString(playerId.toString()), GameId.fromString(gameId)));
    }

    @Override
    public PlayerGameStats save(PlayerGameStats stats) {
        PlayerStatsEntity entity = mapper.toNewEntity(stats);
        return mapper.toDomain(statsRepo.save(entity));
    }
}