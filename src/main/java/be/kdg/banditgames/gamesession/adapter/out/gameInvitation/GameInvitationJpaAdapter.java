package be.kdg.banditgames.gamesession.adapter.out.gameInvitation;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.LoadGameInvitationPort;
import be.kdg.banditgames.gamesession.port.out.gameInvitation.SaveGameInvitationPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GameInvitationJpaAdapter implements LoadGameInvitationPort, SaveGameInvitationPort {

    private final GameInvitationJpaRepository repository;
    private final GameInvitationEntityMapper mapper;

    public GameInvitationJpaAdapter(GameInvitationJpaRepository repository, GameInvitationEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<GameInvitation> loadById(InvitationId id) {
        return repository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<GameInvitation> loadPendingByInvitee(UUID inviteeId) {
        return repository.findByInviteeIdAndStatus(inviteeId, InvitationStatus.PENDING.name())
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<GameInvitation> loadPendingByInviter(UUID inviterId) {
        return repository.findByInviterIdAndStatus(inviterId, InvitationStatus.PENDING.name())
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<GameInvitation> loadPendingForPlayer(UUID playerId) {
        return repository.findByPlayerIdAndStatus(playerId, InvitationStatus.PENDING.name())
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public GameInvitation save(GameInvitation invitation) {
        GameInvitationEntity entity = mapper.toEntity(invitation);
        return mapper.toDomain(repository.save(entity));
    }
}
