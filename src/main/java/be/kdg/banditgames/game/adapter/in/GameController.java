package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.GameQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {
    
    private final GameQueryService gameQueryService;
    
    public GameController(GameQueryService gameQueryService) {
        this.gameQueryService = gameQueryService;
    }
    
    @GetMapping("/games")
    @PreAuthorize("hasAnyRole('player', 'developer')")

    public ResponseEntity<List<GameResponse>> getAvailableGames(Authentication authentication) {
        List<Game> games = gameQueryService.getAvailableGames();
        
        List<GameResponse> responses = games.stream()
                .map(game -> new GameResponse(
                    game.getId().toString(),
                    game.getMaxPlayers(),
                    game.getDescription(),
                    game.isAvailable()
                ))
                .toList();
        
        return ResponseEntity.ok(responses);
    }
    
    public record GameResponse(
        String gameId,
        int maxPlayers,
        String description,
        boolean isAvailable
    ) {}
}



