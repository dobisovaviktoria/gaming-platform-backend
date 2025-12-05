package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.adapter.in.response.JoinLobbyResponse;

public interface CheckLobbyStatusUseCase {
    JoinLobbyResponse checkLobby(CheckLobbyStatusCommand command);
}
