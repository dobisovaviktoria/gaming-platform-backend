package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@PreAuthorize("hasAnyRole('player', 'developer')")

public class GameSessionController {

    private final GameSessionRepositoryPort sessionRepo;
    private final CompleteGameSessionUseCase completeSessionUseCase;

    public GameSessionController(GameSessionRepositoryPort sessionRepo,
                                 CompleteGameSessionUseCase completeSessionUseCase) {
        this.sessionRepo = sessionRepo;
        this.completeSessionUseCase = completeSessionUseCase;
    }

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession(
            @RequestBody CreateSessionRequest request,
            Authentication authentication) {

        GameSession session = GameSession.create(request.gameId(), request.playerIds());
        GameSession saved = sessionRepo.save(session);

        return ResponseEntity.ok(new CreateSessionResponse(
                saved.getId().value(),
                saved.getGameId(),
                saved.getPlayerIds()
        ));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<Void> completeSession(
            @PathVariable UUID sessionId,
            @RequestBody CompleteSessionRequest request,
            Authentication authentication) {

        completeSessionUseCase.completeSession(sessionId, request.winnerId());
        return ResponseEntity.ok().build();
    }

    public record CreateSessionRequest(String gameId, List<UUID> playerIds) {}
    public record CreateSessionResponse(UUID sessionId, String gameId, List<UUID> playerIds) {}
    public record CompleteSessionRequest(UUID winnerId) {}
}
