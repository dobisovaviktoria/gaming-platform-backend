package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.game.adapter.in.request.AddGameDto;
import be.kdg.banditgames.game.adapter.in.response.GameResponseDto;
import be.kdg.banditgames.game.adapter.in.response.GeneratedDataResponse;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GeneratedData;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import be.kdg.banditgames.game.port.in.*;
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
    
    private final RetrieveGameUseCase retrieveGameUseCase;
    private final AddGameUseCase addGameUseCase;
    private final ApproveGameUseCase approveGameUseCase;
    private final RejectGameUseCase rejectGameUseCase;
    private final RetrieveGeneratedDataUseCase retrieveGeneratedDataUseCase;

    public GameController(RetrieveGameUseCase retrieveGameUseCase, AddGameUseCase addGameUseCase, ApproveGameUseCase approveGameUseCase, RejectGameUseCase rejectGameUseCase, RetrieveGeneratedDataUseCase retrieveGeneratedDataUseCase) {
        this.retrieveGameUseCase = retrieveGameUseCase;
        this.addGameUseCase = addGameUseCase;
        this.approveGameUseCase = approveGameUseCase;
        this.rejectGameUseCase = rejectGameUseCase;
        this.retrieveGeneratedDataUseCase = retrieveGeneratedDataUseCase;
    }
    
    @GetMapping()
    public ResponseEntity<List<GameResponseDto>> getAvailableGames(Authentication authentication) {
        List<Game> games = retrieveGameUseCase.getAllApprovedGames();
        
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

    @GetMapping("/waiting")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<GameResponseDto>> getWaitingGames() {
        List<Game> games = retrieveGameUseCase.getAllNonApprovedGames();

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

    @GetMapping("/generated")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<GeneratedDataResponse>> getGeneratedData() {
        List<GeneratedData> data = retrieveGeneratedDataUseCase.retrieve();

        List<GeneratedDataResponse> responses = data.stream()
                .map(dataPiece -> new GeneratedDataResponse(
                        dataPiece.getId().id().toString(),
                        dataPiece.getWins(),
                        dataPiece.getDraws(),
                        dataPiece.getLosses(),
                        dataPiece.getGame(),
                        dataPiece.getPath(),
                        dataPiece.getPlayer1(),
                        dataPiece.getPlayer2()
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

    @PostMapping("{id}/approve")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<GameResponseDto> approveGame(@PathVariable String id) {
        Game game = approveGameUseCase.approveGame(UUID.fromString(id));

        GameResponseDto response = new GameResponseDto(
                game.id().toString(),
                game.name(),
                game.url(),
                game.pictureUrl(),
                game.description(),
                game.rules(),
                game.maxPlayers()
        );

        return  ResponseEntity.ok(response);
    }

    @PostMapping("{id}/reject")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> rejectGame(@PathVariable String id) {
        rejectGameUseCase.rejectGame(UUID.fromString(id));

        return  ResponseEntity.ok().build();
    }
}



