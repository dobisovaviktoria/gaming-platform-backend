package be.kdg.banditgames.player.adapter.out.playerStats;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.springframework.stereotype.Component;

@Component
public class PlayerStatsEntityMapper {

    public PlayerGameStats toDomain(PlayerStatsEntity entity) {
        return new PlayerGameStats(
                entity.getId(),
                PlayerId.fromString(entity.getPlayerId().toString()),
                GameId.fromString(entity.getGameId()),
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

    public PlayerStatsEntity toNewEntity(PlayerGameStats playerGameStats) {
        return new PlayerStatsEntity(
                playerGameStats.id(),
                playerGameStats.playerId().value(),
                playerGameStats.gameId().toString(),
                playerGameStats.wins(),
                playerGameStats.losses(),
                playerGameStats.draws(),
                playerGameStats.gamesPlayed(),
                playerGameStats.totalScore(),
                playerGameStats.totalKills(),
                playerGameStats.currentWinStreak(),
                playerGameStats.perfectGames());
    }
}
