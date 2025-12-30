package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.gamesession.adapter.in.request.JoinLobbyRequest;
import be.kdg.banditgames.gamesession.adapter.in.response.JoinLobbyResponse;
import be.kdg.banditgames.gamesession.port.in.CheckLobbyStatusCommand;
import be.kdg.banditgames.gamesession.port.in.JoinLobbyCommand;
import be.kdg.banditgames.gamesession.port.in.JoinLobbyUseCase;
import be.kdg.banditgames.gamesession.port.in.CheckLobbyStatusUseCase;
import be.kdg.banditgames.player.port.in.PlayerProfileUseCase;
import be.kdg.banditgames.player.port.in.commands.GetCurrentUserCommand;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {

    private final JoinLobbyUseCase joinLobbyUseCase;
    private final CheckLobbyStatusUseCase checkStatusUseCase;
    private final PlayerProfileUseCase playerProfileUseCase;

    public LobbyController(JoinLobbyUseCase joinLobbyUseCase,
                           CheckLobbyStatusUseCase checkStatusUseCase,
                           PlayerProfileUseCase playerProfileUseCase) {
        this.joinLobbyUseCase = joinLobbyUseCase;
        this.checkStatusUseCase = checkStatusUseCase;
        this.playerProfileUseCase = playerProfileUseCase;
    }

    @PostMapping("/join")
    public ResponseEntity<JoinLobbyResponse> joinLobby(
            @RequestBody JoinLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        var userCommand = new GetCurrentUserCommand(
                jwt.getClaimAsString("sub"),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("preferred_username")
        );
        var player = playerProfileUseCase.currentPlayer(userCommand);

        var command = new JoinLobbyCommand(UUID.fromString(request.gameId()), player.id().value());
        var result = joinLobbyUseCase.joinLobby(command);

        return ResponseEntity.ok(new JoinLobbyResponse(
                result.status(),
                result.sessionId() != null ? result.sessionId() : null,
                result.message()
        ));
    }

    @GetMapping("/status/{gameId}")
    public ResponseEntity<JoinLobbyResponse> checkStatus(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        var userCommand = new GetCurrentUserCommand(
                jwt.getClaimAsString("sub"),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("preferred_username")
        );
        var player = playerProfileUseCase.currentPlayer(userCommand);

        var command = new CheckLobbyStatusCommand(UUID.fromString(gameId), player.id().value());
        var result = checkStatusUseCase.checkLobby(command);

        return ResponseEntity.ok(new JoinLobbyResponse(
                result.status(),
                result.sessionId() != null ? result.sessionId() : null,
                result.message()
        ));
    }
}
