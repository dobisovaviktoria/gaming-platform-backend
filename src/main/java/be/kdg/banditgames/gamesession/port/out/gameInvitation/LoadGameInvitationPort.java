package be.kdg.banditgames.gamesession.port.out.gameInvitation;

import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadGameInvitationPort {
    Optional<GameInvitation> loadById(InvitationId id);
    List<GameInvitation> loadPendingByInvitee(UUID inviteeId);
    List<GameInvitation> loadPendingByInviter(UUID inviterId);
    // Needed to find other pending invitations to expire them
    List<GameInvitation> loadPendingForPlayer(UUID playerId); 
}
