package be.kdg.banditgames.gamesession.adapter.out.lobby;

import be.kdg.banditgames.gamesession.port.out.DeleteLobbyPort;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class LobbyInitializer {

    private final DeleteLobbyPort deleteLobbyPort;

    public LobbyInitializer(DeleteLobbyPort deleteLobbyPort) {
        this.deleteLobbyPort = deleteLobbyPort;
    }

    @PostConstruct
    public void clearLobbiesOnStartup() {
        deleteLobbyPort.deleteAll();
    }
}
