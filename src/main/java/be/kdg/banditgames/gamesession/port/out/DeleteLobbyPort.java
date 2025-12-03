package be.kdg.banditgames.gamesession.port.out;

import java.util.UUID;

public interface DeleteLobbyPort {
    void deleteById(UUID ticketId);
    void deleteAll();
}
