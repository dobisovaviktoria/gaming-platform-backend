package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlayerQueryServiceImpl implements PlayerQueryService {
    
    private final PlayerRepositoryPort playerRepositoryPort;

    public PlayerQueryServiceImpl(PlayerRepositoryPort playerRepositoryPort) {
        this.playerRepositoryPort = playerRepositoryPort;
    }


    @Override
    @Transactional
    public Player getCurrentPlayer(GetCurrentUserQuery command) {
        Optional<Player> existingPlayer = playerRepositoryPort.loadByAuthId(command.keycloakId());

        if (existingPlayer.isPresent()) {
            return existingPlayer.get();
        }

        // Player doesn't exist in our DB yet -> Create them
        Player newPlayer = Player.createNew(
                new Username(command.username()),
                new Email(command.email())
        );

        return playerRepositoryPort.savePlayer(newPlayer, command.keycloakId());
    }



    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayerFriends(GetPlayerFriendsQuery query) {
        List<Friendship> acceptedFriendships = playerRepositoryPort.findAcceptedFriendshipsForPlayer(
                query.playerId()
        );

        List<PlayerId> friendIds = acceptedFriendships.stream()
                .map(friendship ->
                        friendship.getRequesterId().equals(query.playerId()) ?
                                friendship.getRecipientId() : friendship.getRequesterId())
                .toList();

        return friendIds.stream()
                .map(playerId -> playerRepositoryPort.loadByPlayerId(playerId)
                        .orElseThrow(() -> new PlayerNotFoundException(playerId)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> getPlayerFriendships(PlayerId playerId) {
        return playerRepositoryPort.findFriendshipsInvolvingPlayer(playerId);
    }



    @Override
    @Transactional(readOnly = true)
    public List<Player> getAllPlayers() {
        return playerRepositoryPort.findAllPlayers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> getPendingFriendRequests(PlayerId playerId) {
        return playerRepositoryPort.findPendingFriendRequestsForPlayer(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Player getPlayerProfile(PlayerId playerId) {
        return playerRepositoryPort.loadByPlayerId(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerWithStatus> getAllPlayersWithStatus(PlayerId observerId) {
        List<Player> allPlayers = playerRepositoryPort.findAllPlayers();
        List<Friendship> observerFriendships = playerRepositoryPort.findFriendshipsInvolvingPlayer(observerId);

        return allPlayers.stream()
                .filter(player -> !player.getId().equals(observerId)) // filter yourself out
                .map(player -> {
                    boolean connected = isConnected(observerFriendships, observerId, player.getId());
                    return new PlayerWithStatus(player, connected);
                })
                .collect(Collectors.toList());
    }

    private boolean isConnected(List<Friendship> friendships, PlayerId me, PlayerId other) {
        return friendships.stream().anyMatch(f -> {
            if (f.getStatus() == FriendshipStatus.REJECTED) return false;

            return (f.getRequesterId().equals(me) && f.getRecipientId().equals(other)) ||
                    (f.getRequesterId().equals(other) && f.getRecipientId().equals(me));
        });
    }
}

