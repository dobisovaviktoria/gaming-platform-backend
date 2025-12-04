package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.game.adapter.in.request.AddGameDto;
import be.kdg.banditgames.game.adapter.in.response.GameResponseDto;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import be.kdg.banditgames.game.port.in.AddGameUseCase;
import be.kdg.banditgames.game.port.in.RetrieveGameUseCase;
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
@PreAuthorize("hasAnyRole('player', 'developer')")
public class GameController {
    
    private final RetrieveGameUseCase retrieveGameUseCase;
    private final AddGameUseCase addGameUseCase;
    
    public GameController(RetrieveGameUseCase retrieveGameUseCase,  AddGameUseCase addGameUseCase) {
        this.retrieveGameUseCase = retrieveGameUseCase;
        this.addGameUseCase = addGameUseCase;
    }
    
    @GetMapping()
    @PreAuthorize("hasAnyRole('player', 'developer')")
    public ResponseEntity<List<GameResponseDto>> getAvailableGames(Authentication authentication) {
        List<Game> games = retrieveGameUseCase.getAllGames();
        
        List<GameResponseDto> responses = games.stream()
                .map(game -> new GameResponseDto(
                        game.id().toString(),
                        game.name(),
                        game.url(),
                        game.pictureUrl(),
                        game.description(),
                        game.rules(),
                        game.maxPlayers()
                    )
                )
                .toList();
        
        return ResponseEntity.ok(responses);
    }

    @GetMapping("{id}")
    public ResponseEntity<GameResponseDto> getGameById(@PathVariable String id) {
        Optional<Game> gameOptional = retrieveGameUseCase.getGameById(UUID.fromString(id));
        if (gameOptional.isEmpty()) return ResponseEntity.notFound().build();
        Game game = gameOptional.get();

        GameResponseDto responses = new GameResponseDto(
                game.id().toString(),
                game.name(),
                game.url(),
                game.pictureUrl(),
                game.description(),
                game.rules(),
                game.maxPlayers()
        );

        return ResponseEntity.ok(responses);
    }

    @PostMapping()
    public ResponseEntity<GameResponseDto> addGame(@AuthenticationPrincipal Jwt jwt, @RequestBody AddGameDto gameRequest) {
        System.out.println(jwt.getClaimAsString("sub"));
        Game game = addGameUseCase.addGame(new AddGameCommand(OwnerId.fromString(jwt.getClaimAsString("sub")), gameRequest.name(), gameRequest.url(), gameRequest.pictureUrl(), gameRequest.description(), gameRequest.rules(), gameRequest.maxPlayers()));

        GameResponseDto responses = new GameResponseDto(
                game.id().toString(),
                game.name(),
                game.url(),
                game.pictureUrl(),
                game.description(),
                game.rules(),
                game.maxPlayers()
        );

        return ResponseEntity.ok(responses);
    }
}



