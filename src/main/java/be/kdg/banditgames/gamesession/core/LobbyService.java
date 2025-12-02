package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameRules;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import be.kdg.banditgames.gamesession.domain.valueobject.JoinLobbyResult;
import be.kdg.banditgames.gamesession.domain.valueobject.LobbyStatus;
import be.kdg.banditgames.gamesession.port.in.LobbyUseCase;
import be.kdg.banditgames.gamesession.port.out.GameRulesRepositoryPort;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import be.kdg.banditgames.gamesession.port.out.LobbyRepositoryPort;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LobbyService implements LobbyUseCase {

    private final GameRulesRepositoryPort gameRulesRepository;
    private final LobbyRepositoryPort lobbyRepository;
    private final GameSessionService gameSessionService;
    private final GameSessionRepositoryPort gameSessionRepository;

    public LobbyService(GameRulesRepositoryPort gameRulesRepository,
                        LobbyRepositoryPort lobbyRepository,
                        GameSessionService gameSessionService,
                        GameSessionRepositoryPort gameSessionRepository) {
        this.gameRulesRepository = gameRulesRepository;
        this.lobbyRepository = lobbyRepository;
        this.gameSessionService = gameSessionService;
        this.gameSessionRepository = gameSessionRepository;
    }

    @PostConstruct
    @Transactional
    public void clearLobbyOnStartup() {
        lobbyRepository.deleteAllTickets();
    }

    @Override
    @Transactional
    public JoinLobbyResult joinLobby(UUID gameId, UUID playerId) {
        GameRules rules = gameRulesRepository.findByGameId(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found or not configured for gameplay"));

        int opponentsNeeded = rules.getMaxPlayers() - 1;
        List<LobbyTicket> opponents = lobbyRepository.findOldestTickets(
                gameId,
                playerId,
                opponentsNeeded
        );

        if (opponents.size() >= opponentsNeeded) {

            List<UUID> players = new ArrayList<>();
            players.add(playerId); // Me
            opponents.forEach(ticket -> players.add(ticket.getPlayerId())); // Them

            GameSession session = GameSession.create(gameId.toString(), players);
            gameSessionService.createGameSession(session);

            opponents.forEach(ticket -> lobbyRepository.deleteAllTickets(ticket.getId()));

            lobbyRepository.findByGameIdAndPlayerId(gameId, playerId)
                    .ifPresent(ticket -> lobbyRepository.deleteAllTickets(ticket.getId()));

            return new JoinLobbyResult(
                    LobbyStatus.MATCHED,
                    session.getId().value(),
                    "Match found! Starting game."
            );

        } else {
            if (lobbyRepository.findByGameIdAndPlayerId(gameId, playerId).isEmpty()) {
                LobbyTicket ticket =  LobbyTicket.create(gameId, playerId);
                lobbyRepository.save(ticket);
            }

            return new JoinLobbyResult(LobbyStatus.WAITING, null, "Added to lobby.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public JoinLobbyResult checkLobbyStatus(UUID gameId, UUID playerId) {
        var ticket = lobbyRepository.findByGameIdAndPlayerId(gameId, playerId);

        if (ticket.isPresent()) {
            return new JoinLobbyResult(LobbyStatus.WAITING, null, "Still waiting...");
        } else {
            Optional<GameSession> session = gameSessionRepository.findInProgressSessionByGameAndPlayer(
                    gameId.toString(),
                    playerId
            );

            return session.map(gameSession -> new JoinLobbyResult(
                    LobbyStatus.MATCHED,
                    gameSession.getId().value(),
                    "Match ready!")
            ).orElse(
                    new JoinLobbyResult(LobbyStatus.WAITING, null, "Status check failed. Please rejoin.")
            );
        }
    }
}