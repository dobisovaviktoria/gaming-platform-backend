package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.game.adapter.in.dto.AddGameDTO;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueObject.GameId;
import be.kdg.banditgames.game.domain.valueObject.OwnerId;
import be.kdg.banditgames.game.port.in.GameQueryService;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
        List<Game> games = gameQueryService.getAllGames();
        
        List<GameResponse> responses = games.stream()
                .map(game -> new GameResponse(
                        game.getId().toString(),
                        game.getName(),
                        game.getUrl(),
                        game.getPictureUrl(),
                        game.getDescription(),
                        game.getRules(),
                        game.getMaxPlayers()
                    )
                )
                .toList();
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/games/{id}")
    public ResponseEntity<GameResponse> getGameById(@PathVariable String id) {
        Optional<Game> gameOptional = gameQueryService.getGameById(new GameId(UUID.fromString(id)));
        if (gameOptional.isEmpty()) return ResponseEntity.notFound().build();
        Game game = gameOptional.get();

        GameResponse responses = new GameResponse(
                game.getId().toString(),
                game.getName(),
                game.getUrl(),
                game.getPictureUrl(),
                game.getDescription(),
                game.getRules(),
                game.getMaxPlayers()
        );

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/games")
    public ResponseEntity<GameResponse> addGame(@AuthenticationPrincipal Jwt jwt, @RequestBody AddGameDTO gameRequest) {
        System.out.println(jwt.getClaimAsString("sub"));
        Game game = gameQueryService.addGame(new AddGameCommand(OwnerId.fromString(jwt.getClaimAsString("sub")), gameRequest.name(), gameRequest.url(), gameRequest.pictureUrl(), gameRequest.description(), gameRequest.rules(), gameRequest.maxPlayers()));

        GameResponse responses = new GameResponse(
                game.getId().toString(),
                game.getName(),
                game.getUrl(),
                game.getPictureUrl(),
                game.getDescription(),
                game.getRules(),
                game.getMaxPlayers()
        );

        return ResponseEntity.ok(responses);
    }
    
    public record GameResponse(
        String id,
        String name,
        String url,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
    ) {}
}



