package be.kdg.banditgames.player.adapter.out.friendship;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.SaveFriendshipPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class FriendshipJpaAdapter implements LoadFriendshipPort, SaveFriendshipPort {

    private final FriendshipJpaRepository friendshipJpaRepository;
    private final FriendshipEntityMapper friendshipEntityMapper;

    public FriendshipJpaAdapter(FriendshipJpaRepository friendshipJpaRepository, FriendshipEntityMapper friendshipEntityMapper) {
        this.friendshipJpaRepository = friendshipJpaRepository;
        this.friendshipEntityMapper = friendshipEntityMapper;
    }

    @Override
    public Optional<Friendship> findFriendshipById(FriendshipId friendshipId) {
        return friendshipJpaRepository.findById(friendshipId.value())
                .map(friendshipEntityMapper::toDomain);
    }

    @Override
    public Optional<Friendship> findExistingFriendship(PlayerId playerId1, PlayerId playerId2) {
        List<FriendshipJpaEntity> friendships = friendshipJpaRepository.findByRequesterIdOrRecipientId(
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
        List<FriendshipJpaEntity> asRequester = friendshipJpaRepository.findByRequesterId(playerId.value());
        // Get friendships where player is recipient
        List<FriendshipJpaEntity> asRecipient = friendshipJpaRepository.findByRecipientId(playerId.value());

        // Filter to only accepted ones
        List<FriendshipJpaEntity> acceptedAsRequester = asRequester.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .toList();

        List<FriendshipJpaEntity> acceptedAsRecipient = asRecipient.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .toList();

        return Stream.concat(acceptedAsRequester.stream(), acceptedAsRecipient.stream())
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findPendingFriendRequestsForPlayer(PlayerId playerId) {
        // 1. Get all friendships where this player is the recipient
        List<FriendshipJpaEntity> asRecipient = friendshipJpaRepository.findByRecipientId(playerId.value());

        // 2. Filter to only PENDING ones using Java Streams
        return asRecipient.stream()
                .filter(f -> f.getStatus() == FriendshipStatus.PENDING)
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findFriendshipsInvolvingPlayer(PlayerId playerId) {
        // Find all friendships where this player is either requester or recipient
        List<FriendshipJpaEntity> asRequester = friendshipJpaRepository.findByRequesterId(playerId.value());
        List<FriendshipJpaEntity> asRecipient = friendshipJpaRepository.findByRecipientId(playerId.value());

        return Stream.concat(asRequester.stream(), asRecipient.stream())
                .map(friendshipEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Friendship saveFriendship(Friendship friendship) {
        FriendshipJpaEntity entity = friendshipEntityMapper.toEntity(friendship);
        FriendshipJpaEntity savedEntity = friendshipJpaRepository.save(entity);
        return friendshipEntityMapper.toDomain(savedEntity);
    }
}
