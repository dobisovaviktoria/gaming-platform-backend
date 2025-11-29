package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.out.AchievementRepositoryPort;
import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerAchievementRepositoryPort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players")
public class PlayerAchievementController {

    private final PlayerAchievementRepositoryPort playerAchievementRepo;
    private final AchievementRepositoryPort achievementRepo;

    public PlayerAchievementController(PlayerAchievementRepositoryPort playerAchievementRepo,
                                       AchievementRepositoryPort achievementRepo) {
        this.playerAchievementRepo = playerAchievementRepo;
        this.achievementRepo = achievementRepo;
    }

    @GetMapping("/{playerId}/games/{gameId}/achievements")
    public ResponseEntity<PlayerAchievementsResponse> getPlayerAchievementsForGame(
            @PathVariable UUID playerId,
            @PathVariable String gameId,
            Authentication authentication) {

        // Get all achievements for this game
        List<Achievement> allAchievements = achievementRepo.findByGameId(gameId);

        // Get player's progress
        List<PlayerAchievementProgress> progress = playerAchievementRepo.findByPlayerId(new PlayerId(playerId));
        Map<String, PlayerAchievementProgress> progressMap = progress.stream()
                .collect(Collectors.toMap(PlayerAchievementProgress::getAchievementId, p -> p));

        // Combine
        List<AchievementDto> achievements = allAchievements.stream()
                .map(achievement -> {
                    PlayerAchievementProgress p = progressMap.get(achievement.id().toString());
                    return new AchievementDto(
                            achievement.id(),
                            achievement.name(),
                            achievement.description(),
                            achievement.criteria(),
                            p != null && p.isUnlocked(),
                            p != null ? p.getUnlockedAt() : null
                    );
                })
                .toList();

        long unlockedCount = achievements.stream().filter(AchievementDto::unlocked).count();

        return ResponseEntity.ok(new PlayerAchievementsResponse(
                playerId,
                gameId,
                achievements,
                unlockedCount,
                allAchievements.size()
        ));
    }

    @GetMapping("/{playerId}/achievements")
    public ResponseEntity<List<PlayerAchievementProgress>> getAllPlayerAchievements(
            @PathVariable UUID playerId,
            Authentication authentication) {

        List<PlayerAchievementProgress> progress = playerAchievementRepo.findByPlayerId(new PlayerId(playerId));
        return ResponseEntity.ok(progress);
    }

    public record AchievementDto(
            UUID id,
            String name,
            String description,
            String criteria,
            boolean unlocked,
            LocalDateTime unlockedAt
    ) {}

    public record PlayerAchievementsResponse(
            UUID playerId,
            String gameId,
            List<AchievementDto> achievements,
            long unlockedCount,
            long totalCount
    ) {}
}