package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.adapter.in.response.*;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.port.in.FavouriteGameUseCase;
import be.kdg.banditgames.player.port.in.FriendshipRequestUseCase;
import be.kdg.banditgames.player.port.in.PlayerProfileUseCase;
import be.kdg.banditgames.player.port.in.commands.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players")
@PreAuthorize("hasAnyRole('player', 'developer')")

public class PlayerController {

    private final PlayerProfileUseCase playerProfileUseCase;
    private final FriendshipRequestUseCase friendshipRequestUseCase;
    private final FavouriteGameUseCase favouriteGameUseCase;
    private final PlayerDTOMapper mapper;

    public PlayerController(PlayerProfileUseCase playerProfileUseCase, FriendshipRequestUseCase friendshipRequestUseCase, PlayerDTOMapper mapper, FavouriteGameUseCase favouriteGameUseCase) {
        this.playerProfileUseCase = playerProfileUseCase;
        this.friendshipRequestUseCase = friendshipRequestUseCase;
        this.favouriteGameUseCase = favouriteGameUseCase;
        this.mapper = mapper;
    }

    @GetMapping("/current")
    public ResponseEntity<PlayerProfileResponse> getCurrentPlayer(@AuthenticationPrincipal Jwt jwt) {
        Player player = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));
        return ResponseEntity.ok(mapper.toProfileResponse(player));
    }

    @GetMapping
    public ResponseEntity<List<PlayerSearchResponse>> getAllPlayersList(@AuthenticationPrincipal Jwt jwt) {
        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        List<PlayerWithStatus> results = playerProfileUseCase.allPlayersWithStatus(me.id());

        List<PlayerSearchResponse> response = results.stream()
                .map(mapper::toSearchResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerBasicInfoResponse> getPlayerProfile(
            @PathVariable String playerId) {
        Player player = playerProfileUseCase.playerProfile(PlayerId.fromString(playerId));
        return ResponseEntity.ok(mapper.toBasicResponse(player));
    }

    @GetMapping("/friends")
    public ResponseEntity<List<PlayerBasicInfoResponse>> getFriendsList(@AuthenticationPrincipal Jwt jwt) {
        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        List<Player> friends = playerProfileUseCase.playerFriends(me.id());

        return ResponseEntity.ok(friends.stream()
                .map(mapper::toBasicResponse)
                .collect(Collectors.toList()));
    }

    @PostMapping("/{playerId}/friends")
    public ResponseEntity<FriendshipResponse> sendFriendRequest(
            @PathVariable String playerId,
            @AuthenticationPrincipal Jwt jwt) {

        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        Friendship friendship = friendshipRequestUseCase.sendFriendRequest(
                new SendFriendRequestCommand(me.id(), PlayerId.fromString(playerId))
        );
        return ResponseEntity.ok(mapper.toFriendshipResponse(friendship));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendRequestResponse>> getPendingRequests(@AuthenticationPrincipal Jwt jwt) {
        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        List<Friendship> requests = playerProfileUseCase.pendingFriendRequests(me.id());

        List<FriendRequestResponse> response = requests.stream()
                .map(friendship -> {
                    Player requester = playerProfileUseCase.playerProfile(friendship.requesterId());
                    return mapper.toRequestResponse(friendship, requester);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/friends/{friendshipId}/accept")
    public ResponseEntity<FriendshipResponse> acceptFriendRequest(
            @PathVariable String friendshipId,
            @AuthenticationPrincipal Jwt jwt) {

        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        Friendship friendship = friendshipRequestUseCase.acceptFriendRequest(
                new AcceptFriendRequestCommand(
                        FriendshipId.fromString(friendshipId),
                        me.id()
                )
        );
        return ResponseEntity.ok(mapper.toFriendshipResponse(friendship));
    }

    @PostMapping("/friends/{friendshipId}/reject")
    public ResponseEntity<FriendshipResponse> rejectFriendRequest(
            @PathVariable String friendshipId,
            @AuthenticationPrincipal Jwt jwt) {

        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        Friendship friendship = friendshipRequestUseCase.rejectFriendRequest(
                new RejectFriendRequestCommand(
                        FriendshipId.fromString(friendshipId),
                        me.id()
                )
        );
        return ResponseEntity.ok(mapper.toFriendshipResponse(friendship));
    }

    @PostMapping("/{playerId}/block")
    public ResponseEntity<FriendshipResponse> blockPlayer(
            @PathVariable String playerId,
            @AuthenticationPrincipal Jwt jwt) {

        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        Friendship friendship = friendshipRequestUseCase.blockPlayer(
                new BlockPlayerCommand(me.id(), PlayerId.fromString(playerId))
        );
        return ResponseEntity.ok(mapper.toFriendshipResponse(friendship));
    }

    @PostMapping("/favorites/{gameId}")
    public ResponseEntity<Void> addFavoriteGame(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {


        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        favouriteGameUseCase.addFavoriteGame(
                new AddFavoriteGameCommand(me.id(), GameId.fromString(gameId))
        );

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/favorites/{gameId}")
    public ResponseEntity<Void> removeFavoriteGame(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {

        Player me = playerProfileUseCase.currentPlayer(extractUserCommand(jwt));

        favouriteGameUseCase.removeFavoriteGame(
                new RemoveFavoriteGameCommand(me.id(), GameId.fromString(gameId))
        );

        return ResponseEntity.ok().build();
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationDTO>> getNotifications(@AuthenticationPrincipal Jwt jwt) {
        Player me = playerQueryService.getCurrentPlayer(extractUserCommand(jwt));

        List<Player> friends = playerQueryService.getPlayerFriends(new GetPlayerFriendsQuery(me.getId()));
        List<Friendship> requests = playerQueryService.getPendingFriendRequests(me.getId());
//        List<PlayerAchievementProgress> achievements = playerAchievementRepo.findByPlayerId(me.getId());

        List<NotificationDTO> notifications = new ArrayList<>();
        notifications.addAll(friends.stream().map(friend -> new NotificationDTO(friend.getId().toString(), String.format("%s became your friend.", friend.getUsername().value()), NotificationType.FRIEND_ADDED, LocalDateTime.now())).toList());
        notifications.addAll(requests.stream().map(request -> {
            Player person = playerQueryService.getPlayerProfile(request.getRequesterId());
            return new NotificationDTO(request.getRequesterId().toString(), String.format("%s wants to be your friend.", person.getUsername().value()), NotificationType.FRIEND_REQUEST, request.getCreatedAt());
        }).toList());

        notifications.add(new NotificationDTO("123e4567-e89b-12d3-a456-426614174000", "You got the award of bullshittery", NotificationType.GAME_ACHIEVEMENT, LocalDateTime.now()));
        notifications.add(new NotificationDTO(UUID.randomUUID().toString(), "You got the award of not giving a fuck", NotificationType.APP_ACHIEVEMENT, LocalDateTime.now()));

        return ResponseEntity.ok(notifications);
    }

    private GetCurrentUserQuery extractUserCommand(Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        if (username == null) {
            username = jwt.getClaimAsString("name");
        }
        return new GetCurrentUserCommand(
                jwt.getClaimAsString("sub"),
                jwt.getClaimAsString("email"),
                username
        );
    }
}
