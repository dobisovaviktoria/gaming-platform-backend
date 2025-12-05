package be.kdg.banditgames.gamesession.port.in;


import be.kdg.banditgames.gamesession.adapter.in.response.JoinLobbyResponse;

public interface JoinLobbyUseCase {
    JoinLobbyResponse joinLobby(JoinLobbyCommand command);
}
