package be.kdg.banditgames.gamesession.adapter.out.lobby;

import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import org.springframework.stereotype.Component;

@Component
public class LobbyEntityMapper {
    public LobbyTicket toDomain(LobbyTicketEntity entity) {
        return LobbyTicket.reconstitute(
                entity.getId(),
                entity.getGameId(),
                entity.getPlayerId(),
                entity.getJoinedAt()
        );
    }

    public LobbyTicketEntity toEntity(LobbyTicket ticket) {
        return new LobbyTicketEntity(
                ticket.id(),
                ticket.gameId(),
                ticket.playerId(),
                ticket.joinedAt()
        );
    }
}
