package be.kdg.banditgames.gamesession.adapter.out.gameInvitation;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;
import org.springframework.stereotype.Component;

@Component
public class GameInvitationEntityMapper {
    public GameInvitation toDomain(GameInvitationEntity entity) {
        return GameInvitation.reconstitute(
                new InvitationId(entity.getId()),
                entity.getInviterId(),
                entity.getInviteeId(),
                entity.getGameId(),
                entity.getUrl(),
                InvitationStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getRespondedAt()
        );
    }

    public GameInvitationEntity toEntity(GameInvitation domain) {
        return new GameInvitationEntity(
                domain.id().value(),
                domain.inviterId(),
                domain.inviteeId(),
                domain.gameId(),
                domain.url(),
                domain.status().name(),
                domain.createdAt(),
                domain.respondedAt()
        );
    }
}
