package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.*;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.port.in.PlayerProfileUseCase;
import be.kdg.banditgames.player.port.in.commands.GetCurrentUserCommand;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PlayerProfileUseCaseImpl implements PlayerProfileUseCase {
    
    private final LoadPlayerPort loadPlayerPort;
    private final LoadFriendshipPort loadFriendshipPort;
    private final SavePlayerPort savePlayerPort;

    public PlayerProfileUseCaseImpl(LoadPlayerPort loadPlayerPort,  LoadFriendshipPort loadFriendshipPort, SavePlayerPort savePlayerPort) {
        this.loadPlayerPort = loadPlayerPort;
        this.loadFriendshipPort = loadFriendshipPort;
        this.savePlayerPort = savePlayerPort;
    }


    @Override
    @Transactional
    public Player currentPlayer(GetCurrentUserCommand command) {
        Optional<Player> existingPlayer = loadPlayerPort.findByAuthId(command.keycloakId());

        if (existingPlayer.isPresent()) {
            return existingPlayer.get();
        }

        // Player doesn't exist in our DB yet -> Create them
        Player newPlayer = Player.create(
                new Username(command.username()),
                new Email(command.email())
        );

        return savePlayerPort.savePlayer(newPlayer, command.keycloakId());
    }



    @Override
    @Transactional(readOnly = true)
    public List<Player> playerFriends(PlayerId playerId) {
        List<Friendship> acceptedFriendships = loadFriendshipPort.findAcceptedFriendshipsForPlayer(playerId);

        List<PlayerId> friendIds = acceptedFriendships.stream()
                .map(friendship ->
                        friendship.requesterId().equals(playerId) ?
                                friendship.recipientId() : friendship.requesterId())
                .toList();

        return friendIds.stream()
                .map(friendID -> loadPlayerPort.findByPlayerId(friendID)
                        .orElseThrow(() -> new PlayerNotFoundException(friendID)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> playerFriendships(PlayerId playerId) {
        return loadFriendshipPort.findFriendshipsInvolvingPlayer(playerId);
    }



    @Override
    @Transactional(readOnly = true)
    public List<Player> allPlayers() {
        return loadPlayerPort.findAllPlayers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Friendship> pendingFriendRequests(PlayerId playerId) {
        return loadFriendshipPort.findPendingFriendRequestsForPlayer(playerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Player playerProfile(PlayerId playerId) {
        return loadPlayerPort.findByPlayerId(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerWithStatus> allPlayersWithStatus(PlayerId observerId) {
        List<Player> allPlayers = loadPlayerPort.findAllPlayers();
        List<Friendship> observerFriendships = loadFriendshipPort.findFriendshipsInvolvingPlayer(observerId);

        return allPlayers.stream()
                .filter(player -> !player.id().equals(observerId)) // filter yourself out
                .map(player -> {
                    boolean connected = isConnected(observerFriendships, observerId, player.id());
                    return new PlayerWithStatus(player, connected);
                })
                .collect(Collectors.toList());
    }

    private boolean isConnected(List<Friendship> friendships, PlayerId me, PlayerId other) {
        return friendships.stream().anyMatch(f -> {
            if (f.status() == FriendshipStatus.REJECTED) return false;

            return (f.requesterId().equals(me) && f.recipientId().equals(other)) ||
                    (f.requesterId().equals(other) && f.recipientId().equals(me));
        });
    }
}

