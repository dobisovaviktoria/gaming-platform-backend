package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.port.in.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {
    
    private final PlayerQueryService playerQueryService;
    
    public PlayerController(PlayerQueryService playerQueryService) {
        this.playerQueryService = playerQueryService;
    }
    
    @GetMapping("/current")
    public ResponseEntity<PlayerProfileResponse> getCurrentPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("preferred_username");

        if (username == null) {
            username = jwt.getClaimAsString("name");
        }
        
        Player player = playerQueryService.getCurrentPlayer(
            new GetCurrentUserQuery(keycloakId, email, username)
        );
        
        PlayerProfileResponse response = new PlayerProfileResponse(
            player.getId().toString(),
            player.getUsername().value(),
            player.getFavoriteGames().stream()
                .map(GameId::toString)
                .toList()
        );
        
        return ResponseEntity.ok(response);
    }
    
    public record PlayerProfileResponse(String playerId, String username, List<String> favoriteGameIds) {}
}
