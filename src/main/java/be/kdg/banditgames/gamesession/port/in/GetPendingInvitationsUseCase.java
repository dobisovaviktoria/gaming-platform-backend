package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import java.util.List;
import java.util.UUID;

public interface GetPendingInvitationsUseCase {
    List<GameInvitation> getPendingInvitations(UUID playerId);
}
