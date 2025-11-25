package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import be.kdg.banditgames.player.port.in.query.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import be.kdg.banditgames.player.port.in.query.GetPlayerFriendsQuery;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

        // Player doesn't exist in our DB yet -> Create them (JIT Provisioning)
        Player newPlayer = Player.createNew(
                new Username(command.username()),
                new Email(command.email())
        );

        return playerRepositoryPort.savePlayer(newPlayer, command.keycloakId());
    }



    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayerFriends(GetPlayerFriendsQuery query) {
        // Get accepted friendships for the player
        List<Friendship> acceptedFriendships = playerRepositoryPort.findAcceptedFriendshipsForPlayer(
                query.playerId()
        );

        //  IDs from friendships
        List<PlayerId> friendIds = acceptedFriendships.stream()
                .map(friendship ->
                        friendship.getRequesterId().equals(query.playerId()) ?
                                friendship.getRecipientId() : friendship.getRequesterId())
                .toList();

        // Get player details for each friend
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
}
