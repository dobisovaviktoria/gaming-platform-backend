package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.LobbyTicket;

public interface SaveLobbyPort {
    LobbyTicket save(LobbyTicket ticket);
}
