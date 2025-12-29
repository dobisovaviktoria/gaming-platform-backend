package be.kdg.banditgames.player.adapter.out.playerStats;

import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public List<PlayerGameStats> findAllStats(UUID playerId){
        return statsRepo.findByPlayerId(playerId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public PlayerGameStats save(PlayerGameStats stats) {
        PlayerStatsEntity entity = mapper.toNewEntity(stats);
        return mapper.toDomain(statsRepo.save(entity));
    }
}