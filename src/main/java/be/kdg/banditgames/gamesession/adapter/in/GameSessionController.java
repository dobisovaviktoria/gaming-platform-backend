package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.gamesession.adapter.in.request.CompleteSessionRequest;
import be.kdg.banditgames.gamesession.adapter.in.request.CreateSessionRequest;
import be.kdg.banditgames.gamesession.adapter.in.response.CreateSessionResponse;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionCommand;
import be.kdg.banditgames.gamesession.port.in.CreateGameSessionCommand;
import be.kdg.banditgames.gamesession.port.in.CreateGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
@PreAuthorize("hasAnyRole('player', 'developer')")
public class GameSessionController {

    private final CreateGameSessionUseCase createSessionUseCase;
    private final CompleteGameSessionUseCase completeSessionUseCase;

    public GameSessionController(CreateGameSessionUseCase createSessionUseCase,
                                 CompleteGameSessionUseCase completeSessionUseCase) {
        this.createSessionUseCase = createSessionUseCase;
        this.completeSessionUseCase = completeSessionUseCase;
    }

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession(@RequestBody CreateSessionRequest request) {
        var command = new CreateGameSessionCommand(request.gameId(), request.playerIds());
        var session = createSessionUseCase.createSession(command);

        return ResponseEntity.ok(new CreateSessionResponse(
                session.id().value(),
                session.gameId(),
                session.playerIds()
        ));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<Void> completeSession(
            @PathVariable String sessionId,
            @RequestBody CompleteSessionRequest request) {
        var command = new CompleteGameSessionCommand(
                java.util.UUID.fromString(sessionId),
                request.winnerId()
        );
        completeSessionUseCase.completeSession(command);
        return ResponseEntity.ok().build();
    }
}
