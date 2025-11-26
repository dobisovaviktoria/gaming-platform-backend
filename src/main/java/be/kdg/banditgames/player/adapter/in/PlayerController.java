package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.PlayerCommandService;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import be.kdg.banditgames.player.port.in.commands.*;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerQueryService playerQueryService;
    private final PlayerCommandService playerCommandService;

    public PlayerController(PlayerQueryService playerQueryService, PlayerCommandService playerCommandService) {
        this.playerQueryService = playerQueryService;
        this.playerCommandService = playerCommandService;
    }

    @GetMapping("/current")
    public ResponseEntity<PlayerProfileResponse> getCurrentPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();

        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");



        Player player = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        // Map to response
        PlayerProfileResponse response = new PlayerProfileResponse(
                player.getId().toString(),
                player.getUsername().value(),
                player.getEmail().value(),
                player.getFavoriteGames().stream()
                        .map(GameId::toString)
                        .collect(Collectors.toList())
        );

        return ResponseEntity.ok(response);
    }



    @GetMapping
    public ResponseEntity<List<PlayerSearchResponse>> getAllPlayersList(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        // 1. Get Current User
        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        // 2. Get All Players
        List<Player> allPlayers = playerQueryService.getAllPlayers();

        // 3. Get Existing Friendships (to check status)
        List<Friendship> friendships = playerQueryService.getPlayerFriendships(currentPlayer.getId());

        // 4. Map to Response with "alreadyConnected" status
        List<PlayerSearchResponse> responses = allPlayers.stream()
                .filter(p -> !p.getId().equals(currentPlayer.getId())) // Don't show myself
                .map(player -> {
                    // Check if there is ANY relationship (Pending, Accepted, Blocked)
                    // We exclude REJECTED so you can try adding them again if needed
                    boolean alreadyConnected = friendships.stream()
                            .anyMatch(friendship ->
                                    !friendship.getStatus().equals(FriendshipStatus.REJECTED) &&
                                            ((friendship.getRequesterId().equals(currentPlayer.getId()) &&
                                                    friendship.getRecipientId().equals(player.getId())) ||
                                                    (friendship.getRecipientId().equals(currentPlayer.getId()) &&
                                                            friendship.getRequesterId().equals(player.getId())))
                            );

                    return new PlayerSearchResponse(
                            player.getId().toString(),
                            player.getUsername().value(),
                            alreadyConnected
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerBasicInfoResponse> getPlayerProfile(
            @PathVariable String playerId) {

        // We verify the user is authenticated, but any user can view another public profile
        Player player = playerQueryService.getPlayerProfile(PlayerId.fromString(playerId));

        return ResponseEntity.ok(new PlayerBasicInfoResponse(
                player.getId().toString(),
                player.getUsername().value()
        ));
    }

    @GetMapping("/friends")
    public ResponseEntity<List<PlayerBasicInfoResponse>> getFriendsList(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        List<Player> friends = playerQueryService.getPlayerFriends(
                new GetPlayerFriendsQuery(currentPlayer.getId())
        );

        List<PlayerBasicInfoResponse> responses = friends.stream()
                .map(player -> new PlayerBasicInfoResponse(
                        player.getId().toString(),
                        player.getUsername().value()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{playerId}/friends")
    public ResponseEntity<FriendshipResponse> sendFriendRequest(
            @PathVariable String playerId,
            Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        Friendship friendship = playerCommandService.sendFriendRequest(
                new SendFriendRequestCommand(
                        currentPlayer.getId(),
                        PlayerId.fromString(playerId)
                )
        );

        return ResponseEntity.ok(new FriendshipResponse(friendship));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendRequestResponse>> getPendingRequests(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        // 1. Get Current User ID
        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        // 2. Get the list of PENDING friendships
        List<Friendship> requests = playerQueryService.getPendingFriendRequests(currentPlayer.getId());

        // 3. Map to DTO (Enriching with Requester's Username)
        List<FriendRequestResponse> response = requests.stream()
                .map(friendship -> {
                    // We need the profile of the person who sent the request
                    Player requester = playerQueryService.getPlayerProfile(friendship.getRequesterId());

                    return new FriendRequestResponse(
                            friendship.getId().toString(), // Use this ID to Accept/Reject
                            requester.getId().toString(),
                            requester.getUsername().value(),
                            friendship.getCreatedAt().toString()
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }



    @PostMapping("/friends/{friendshipId}/accept")
    public ResponseEntity<FriendshipResponse> acceptFriendRequest(
            @PathVariable String friendshipId,
            Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        Friendship friendship = playerCommandService.acceptFriendRequest(
                new AcceptFriendRequestCommand(
                        FriendshipId.fromString(friendshipId),
                        currentPlayer.getId()
                )
        );

        return ResponseEntity.ok(new FriendshipResponse(friendship));
    }

    @PostMapping("/friends/{friendshipId}/reject")
    public ResponseEntity<FriendshipResponse> rejectFriendRequest(
            @PathVariable String friendshipId,
            Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        Friendship friendship = playerCommandService.rejectFriendRequest(
                new RejectFriendRequestCommand(
                        FriendshipId.fromString(friendshipId),
                        currentPlayer.getId()
                )
        );

        return ResponseEntity.ok(new FriendshipResponse(friendship));
    }

    @PostMapping("/{playerId}/block")
    public ResponseEntity<FriendshipResponse> blockPlayer(
            @PathVariable String playerId,
            Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        String email = jwt.getClaimAsString("email");
        String username = jwt.getClaimAsString("name");

        Player currentPlayer = playerQueryService.getCurrentPlayer(
                new GetCurrentUserQuery(keycloakId, email, username)
        );

        Friendship friendship = playerCommandService.blockPlayer(
                new BlockPlayerCommand(
                        currentPlayer.getId(),
                        PlayerId.fromString(playerId)
                )
        );

        return ResponseEntity.ok(new FriendshipResponse(friendship));
    }

    // Response DTOs
    public record PlayerProfileResponse(
            String playerId,
            String username,
            String email, //
            List<String> favoriteGameIds
    ) {}

    public record PlayerSearchResponse(String playerId, String username, boolean alreadyConnected) {}

    public record FriendshipResponse(
            String friendshipId,
            String requesterId,
            String recipientId,
            String status
    ) {
        public FriendshipResponse(Friendship friendship) {
            this(
                    friendship.getId().toString(),
                    friendship.getRequesterId().toString(),
                    friendship.getRecipientId().toString(),
                    friendship.getStatus().name()
            );
        }
    }

    public record FriendRequestResponse(
            String friendshipId,
            String requesterId,
            String requesterName,
            String sentAt
    ) {}

    public record PlayerBasicInfoResponse(String playerId, String username) {}
}
