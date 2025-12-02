package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PlayerStatsJpaAdapter implements PlayerStatsRepositoryPort {

    private final PlayerStatsRepository statsRepo;

    public PlayerStatsJpaAdapter(PlayerStatsRepository statsRepo) {
        this.statsRepo = statsRepo;
    }

    @Override
    public PlayerGameStats getStats(UUID playerId, String gameId) {
        return statsRepo.findByPlayerIdAndGameId(playerId, gameId)
                .map(this::toDomain)
                .orElse(PlayerGameStats.empty());
    }

    @Override
    public void saveStats(UUID playerId, String gameId, PlayerGameStats stats) {
        PlayerStatsEntity entity = statsRepo.findByPlayerIdAndGameId(playerId, gameId)
                .orElseGet(() -> {
                    PlayerStatsEntity newEntity = new PlayerStatsEntity();
                    newEntity.setPlayerId(playerId);
                    newEntity.setGameId(gameId);
                    return newEntity;
                });

        entity.setWins(stats.wins());
        entity.setLosses(stats.losses());
        entity.setDraws(stats.draws());
        entity.setGamesPlayed(stats.gamesPlayed());
        entity.setTotalScore(stats.totalScore());
        entity.setTotalKills(stats.totalKills());
        entity.setCurrentWinStreak(stats.currentWinStreak());
        entity.setPerfectGames(stats.perfectGames());

        statsRepo.save(entity);
    }

    private PlayerGameStats toDomain(PlayerStatsEntity entity) {
        return new PlayerGameStats(
                entity.getWins(),
                entity.getLosses(),
                entity.getDraws(),
                entity.getGamesPlayed(),
                entity.getTotalScore(),
                entity.getTotalKills(),
                entity.getCurrentWinStreak(),
                entity.getPerfectGames()
        );
    }
}