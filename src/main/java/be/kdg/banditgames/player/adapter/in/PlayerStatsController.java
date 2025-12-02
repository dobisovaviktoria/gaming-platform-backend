package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
@PreAuthorize("hasAnyRole('player', 'developer')")

public class PlayerStatsController {

    private final PlayerStatsRepositoryPort statsRepo;

    public PlayerStatsController(PlayerStatsRepositoryPort statsRepo) {
        this.statsRepo = statsRepo;
    }

    @GetMapping("/{playerId}/games/{gameId}/stats")
    public ResponseEntity<PlayerStatsResponse> getPlayerStats(
            @PathVariable UUID playerId,
            @PathVariable String gameId,
            Authentication authentication) {

        PlayerGameStats stats = statsRepo.getStats(playerId, gameId);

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

    public record PlayerStatsResponse(
            UUID playerId,
            String gameId,
            int wins,
            int losses,
            int gamesPlayed,
            int totalScore,
            int totalKills,
            int currentWinStreak,
            int perfectGames
    ) {}
}
