package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.player.adapter.in.response.AchievementDto;
import be.kdg.banditgames.player.adapter.in.response.PlayerAchievementsResponse;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.PlayerAchievementUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players")
public class PlayerAchievementController {

    private final PlayerAchievementUseCase useCase;

    public PlayerAchievementController(PlayerAchievementUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{playerId}/games/{gameId}/achievements")
    public ResponseEntity<PlayerAchievementsResponse> getPlayerAchievementsForGame(
            @PathVariable UUID playerId,
            @PathVariable UUID gameId) {

        var achievements = useCase.getAchievementsForGame(gameId);
        var progressList = useCase.getPlayerProgress(playerId);

        var progressMap = progressList.stream()
                .collect(Collectors.toMap(
                        p -> p.achievementId(),
                        p -> p
                ));

        var dtos = achievements.stream()
                .map(a -> {
                    var p = progressMap.get(a.id().toString());
                    return new AchievementDto(
                            a.id(),
                            a.name(),
                            a.description(),
                            a.criteria(),
                            p != null && p.isUnlocked(),
                            p != null ? p.unlockedAt() : null
                    );
                })
                .toList();

        return ResponseEntity.ok(
                new PlayerAchievementsResponse(
                        playerId,
                        gameId.toString(),
                        dtos,
                        dtos.stream().filter(AchievementDto::unlocked).count(),
                        achievements.size()
                ));
    }

    @GetMapping("/{playerId}/achievements")
    public ResponseEntity<List<PlayerAchievementProgress>> getAllPlayerAchievements(
            @PathVariable UUID playerId,
            Authentication authentication) {

        List<PlayerAchievementProgress> progress = useCase.getPlayerProgress(playerId);
        return ResponseEntity.ok(progress);
    }
}