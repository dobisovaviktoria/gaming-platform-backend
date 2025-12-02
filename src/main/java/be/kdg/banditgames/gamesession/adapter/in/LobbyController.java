package be.kdg.banditgames.gamesession.adapter.in;


import be.kdg.banditgames.gamesession.domain.valueobject.JoinLobbyResult;
import be.kdg.banditgames.gamesession.port.in.LobbyUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {

    private final LobbyUseCase lobbyUseCase;

    public LobbyController(LobbyUseCase lobbyUseCase) {
        this.lobbyUseCase = lobbyUseCase;
    }

    @PostMapping("/join")
    public ResponseEntity<JoinLobbyResponse> joinLobby(
            @RequestBody JoinLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String playerIdStr = jwt.getClaimAsString("sub");

        JoinLobbyResult result = lobbyUseCase.joinLobby(
                UUID.fromString(request.gameId()),
                UUID.fromString(playerIdStr)
        );

        return ResponseEntity.ok(new JoinLobbyResponse(
                result.status().name(),
                result.sessionId() != null ? result.sessionId().toString() : null,
                result.message()
        ));
    }

    @GetMapping("/status/{gameId}")
    public ResponseEntity<JoinLobbyResponse> checkStatus(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {

        String playerIdStr = jwt.getClaimAsString("sub");

        JoinLobbyResult result = lobbyUseCase.checkLobbyStatus(
                UUID.fromString(gameId),
                UUID.fromString(playerIdStr)
        );

        return ResponseEntity.ok(new JoinLobbyResponse(
                result.status().name(),
                result.sessionId() != null ? result.sessionId().toString() : null,
                result.message()
        ));
    }

    public record JoinLobbyRequest(String gameId) {}
    public record JoinLobbyResponse(String status, String sessionId, String message) {}
}
