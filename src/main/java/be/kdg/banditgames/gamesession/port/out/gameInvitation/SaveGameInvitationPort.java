package be.kdg.banditgames.gamesession.port.out.gameInvitation;

import be.kdg.banditgames.gamesession.domain.GameInvitation;

public interface SaveGameInvitationPort {
    GameInvitation save(GameInvitation invitation);
}
