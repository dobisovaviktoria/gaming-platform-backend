package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.player.adapter.in.response.PlayerStatsResponse;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/players")
@PreAuthorize("hasAnyRole('player', 'developer')")
public class PlayerStatsController {

    private final PlayerStatsUseCase playerStatsUseCase;

    public PlayerStatsController(PlayerStatsUseCase playerStatsUseCase) {
        this.playerStatsUseCase = playerStatsUseCase;
    }

    @GetMapping("/{playerId}/games/{gameId}/stats")
    public ResponseEntity<PlayerStatsResponse> getPlayerStats(
            @PathVariable UUID playerId,
            @PathVariable String gameId) {

        PlayerGameStats stats = playerStatsUseCase.getStats(playerId, gameId);

        return ResponseEntity.ok(new PlayerStatsResponse(
                playerId,
                gameId,
                stats.wins(),
                stats.losses(),
                stats.gamesPlayed(),
                stats.totalScore(),
                stats.totalKills(),
                stats.currentWinStreak(),
                stats.perfectGames()
        ));
    }

    @GetMapping("/{playerId}/stats")
    public ResponseEntity<List<PlayerStatsResponse>> getAllPlayerStats(
            @PathVariable UUID playerId) {

        List<PlayerGameStats> allStats = playerStatsUseCase.getAllStats(playerId);

        List<PlayerStatsResponse> response = allStats.stream()
                .map(stats -> new PlayerStatsResponse(
                        playerId,
                        stats.gameId().toString(),
                        stats.wins(),
                        stats.losses(),
                        stats.gamesPlayed(),
                        stats.totalScore(),
                        stats.totalKills(),
                        stats.currentWinStreak(),
                        stats.perfectGames()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }
}
