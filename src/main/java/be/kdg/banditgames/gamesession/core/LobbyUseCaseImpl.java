package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.adapter.in.response.JoinLobbyResponse;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import be.kdg.banditgames.gamesession.domain.valueobject.GameRules;
import be.kdg.banditgames.gamesession.domain.valueobject.LobbyStatus;
import be.kdg.banditgames.gamesession.port.in.CheckLobbyStatusCommand;
import be.kdg.banditgames.gamesession.port.in.CheckLobbyStatusUseCase;
import be.kdg.banditgames.gamesession.port.in.JoinLobbyCommand;
import be.kdg.banditgames.gamesession.port.in.JoinLobbyUseCase;
import be.kdg.banditgames.gamesession.port.out.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LobbyUseCaseImpl implements JoinLobbyUseCase, CheckLobbyStatusUseCase {

    private final LoadGameRulesPort loadGameRulesPort;
    private final LoadLobbyPort loadLobbyPort;
    private final LoadGameSessionPort loadGameSessionPort;
    private final SaveGameSessionPort saveGameSessionPort;
    private final SaveLobbyPort saveLobbyPort;
    private final DeleteLobbyPort deleteLobbyPort;

    public LobbyUseCaseImpl(LoadGameRulesPort loadGameRulesPort, LoadLobbyPort loadLobbyPort,  SaveGameSessionPort saveGameSessionPort,  LoadGameSessionPort loadGameSessionPort, SaveLobbyPort saveLobbyPort, DeleteLobbyPort deleteLobbyPort) {
        this.loadGameRulesPort = loadGameRulesPort;
        this.loadLobbyPort = loadLobbyPort;
        this.saveGameSessionPort = saveGameSessionPort;
        this.loadGameSessionPort = loadGameSessionPort;
        this.saveLobbyPort = saveLobbyPort;
        this.deleteLobbyPort = deleteLobbyPort;
    }

    @Override
    public JoinLobbyResponse joinLobby(JoinLobbyCommand command) {
        GameRules rules = loadGameRulesPort.getByGameId(command.gameId())
                .orElseThrow(() -> new IllegalArgumentException("Game not found or not configured: " + command.gameId()));

        int opponentsNeeded = rules.maxPlayers() - 1;
        List<LobbyTicket> opponents = loadLobbyPort.getOldestByGameExcludingPlayer(
                command.gameId(),
                command.playerId(),
                opponentsNeeded
        );

        if (opponents.size() >= opponentsNeeded) {
            return matchPlayers(command, opponents, rules);
        } else {
            return addToLobby(command);
        }
    }

    @Override
    public JoinLobbyResponse checkLobby(CheckLobbyStatusCommand command) {
        var ticket = loadLobbyPort.getByGameAndPlayer(command.gameId(), command.playerId());

        if (ticket.isPresent()) {
            return new JoinLobbyResponse(LobbyStatus.WAITING.toString(), null, "Still waiting...");
        }

        var session = loadGameSessionPort.getInProgressSessionByGameAndPlayer(
                command.gameId().toString(),
                command.playerId()
        );

        return session.map(gameSession -> new JoinLobbyResponse(
                LobbyStatus.MATCHED.toString(),
                gameSession.id().value().toString(),
                "Match ready!"
        )).orElseGet(() -> new JoinLobbyResponse(LobbyStatus.WAITING.toString(), null, "Status check failed. Please rejoin."));

    }

    private JoinLobbyResponse matchPlayers(JoinLobbyCommand command, List<LobbyTicket> opponents, GameRules rules) {
        List<UUID> players = new ArrayList<>();
        players.add(command.playerId());
        opponents.forEach(ticket -> players.add(ticket.playerId()));

        GameSession session = GameSession.create(command.gameId().toString(), players);
        GameSession saved = saveGameSessionPort.save(session);

        opponents.forEach(ticket -> deleteLobbyPort.deleteById(ticket.id()));
        loadLobbyPort.getByGameAndPlayer(command.gameId(), command.playerId())
                .ifPresent(ticket -> deleteLobbyPort.deleteById(ticket.id()));

        return new JoinLobbyResponse(
                LobbyStatus.MATCHED.toString(),
                saved.id().value().toString(),
                "Match found! Starting game."
        );
    }

    private JoinLobbyResponse addToLobby(JoinLobbyCommand command) {
        if (loadLobbyPort.getByGameAndPlayer(command.gameId(), command.playerId()).isEmpty()) {
            LobbyTicket ticket = LobbyTicket.create(command.gameId(), command.playerId());
            saveLobbyPort.save(ticket);
        }
        return new JoinLobbyResponse(LobbyStatus.WAITING.toString(), null, "Added to lobby.");
    }
}
