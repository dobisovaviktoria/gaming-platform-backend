package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class PlayerJpaAdapter implements PlayerRepositoryPort {

    private final PlayerRepository playerRepository;
    private final FriendshipRepository friendshipRepository;
    private final PlayerEntityMapper playerEntityMapper;
    private final FriendshipEntityMapper friendshipEntityMapper;

    public PlayerJpaAdapter(PlayerRepository playerRepository, FriendshipRepository friendshipRepository, PlayerEntityMapper playerEntityMapper, FriendshipEntityMapper friendshipEntityMapper) {
        this.playerRepository = playerRepository;
        this.friendshipRepository = friendshipRepository;
        this.playerEntityMapper = playerEntityMapper;
        this.friendshipEntityMapper = friendshipEntityMapper;
    }

    @Override
    public Optional<Player> loadByAuthId(String authId) {
        return playerRepository.findByAuthId(authId)
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Optional<Player> loadByPlayerId(PlayerId playerId) {
        return playerRepository.findById(playerId.value())
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Player savePlayer(Player player, String authId) {
        PlayerEntity entity = playerEntityMapper.toEntity(player);
        entity.setAuthId(authId);
        PlayerEntity savedEntity = playerRepository.save(entity);
        return playerEntityMapper.toDomain(savedEntity);
    }



    @Override
    public List<Player> findAllPlayers() {
        return playerRepository.findAll().stream()
                .map(playerEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Friendship> findFriendshipById(FriendshipId friendshipId) {
        return friendshipRepository.findById(friendshipId.value())
                .map(friendshipEntityMapper::toDomain);
    }

    @Override
    public Optional<Friendship> findExistingFriendship(PlayerId playerId1, PlayerId playerId2) {
        List<FriendshipEntity> friendships = friendshipRepository.findByRequesterIdOrRecipientId(
                playerId1.value(),
                playerId2.value()
        );

        return friendships.stream()
                .filter(f ->
                        (f.getRequesterId().equals(playerId1.value()) && f.getRecipientId().equals(playerId2.value())) ||
                                (f.getRequesterId().equals(playerId2.value()) && f.getRecipientId().equals(playerId1.value()))
                )
                .findFirst()
                .map(friendshipEntityMapper::toDomain);
    }



    @Override
    public List<Friendship> findAcceptedFriendshipsForPlayer(PlayerId playerId) {
        // Get friendships where player is requester
        List<FriendshipEntity> asRequester = friendshipRepository.findByRequesterId(playerId.value());
        // Get friendships where player is recipient
        List<FriendshipEntity> asRecipient = friendshipRepository.findByRecipientId(playerId.value());

        // Filter to only accepted ones
        List<FriendshipEntity> acceptedAsRequester = asRequester.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .toList();

        List<FriendshipEntity> acceptedAsRecipient = asRecipient.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .toList();

        return Stream.concat(acceptedAsRequester.stream(), acceptedAsRecipient.stream())
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findPendingFriendRequestsForPlayer(PlayerId playerId) {
        // 1. Get all friendships where this player is the recipient
        List<FriendshipEntity> asRecipient = friendshipRepository.findByRecipientId(playerId.value());

        // 2. Filter to only PENDING ones using Java Streams
        return asRecipient.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.PENDING)
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findFriendshipsInvolvingPlayer(PlayerId playerId) {
        // Find all friendships where this player is either requester or recipient
        List<FriendshipEntity> asRequester = friendshipRepository.findByRequesterId(playerId.value());
        List<FriendshipEntity> asRecipient = friendshipRepository.findByRecipientId(playerId.value());

        return Stream.concat(asRequester.stream(), asRecipient.stream())
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Friendship saveFriendship(Friendship friendship) {
        FriendshipEntity entity = friendshipEntityMapper.toEntity(friendship);
        FriendshipEntity savedEntity = friendshipRepository.save(entity);
        return friendshipEntityMapper.toDomain(savedEntity);
    }

    @Override
    public void updatePlayer(Player player) {
        PlayerEntity existingEntity = playerRepository.findById(player.getId().value())
                .orElseThrow(() -> new PlayerNotFoundException(player.getId()));

        existingEntity.setUsername(player.getUsername().value());
        existingEntity.setEmail(player.getEmail().value());

        existingEntity.setFavoriteGameIds(
                player.getFavoriteGames().stream()
                        .map(GameId::value)
                        .collect(Collectors.toList())
        );

        playerRepository.save(existingEntity);
    }

    @Override
    public boolean existsPlayerWithId(PlayerId playerId) {
        return playerRepository.existsById(playerId.value());
    }
}
