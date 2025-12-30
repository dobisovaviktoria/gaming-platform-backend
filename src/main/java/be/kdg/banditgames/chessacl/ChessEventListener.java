package be.kdg.banditgames.chessacl;

import be.kdg.banditgames.chessacl.dto.AchievementAcquiredMessage;
import be.kdg.banditgames.chessacl.dto.GameEndedMessage;
import be.kdg.banditgames.chessacl.dto.GameRegisteredMessage;
import be.kdg.banditgames.config.ChessRabbitMQConfig;
import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import be.kdg.banditgames.game.port.in.AddGameUseCase;
import be.kdg.banditgames.game.port.in.RetrieveGameUseCase;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import be.kdg.banditgames.game.port.out.SaveAchievementPort;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.PlayerAchievementUseCase;
import be.kdg.banditgames.player.port.in.commands.UnlockAchievementCommand;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import be.kdg.banditgames.game.port.in.ApproveGameUseCase;

// ...

@Service
public class ChessEventListener {
    private static final Logger log = LoggerFactory.getLogger(ChessEventListener.class);
    private final RetrieveGameUseCase retrieveGameUseCase;
    private final AddGameUseCase addGameUseCase;
    private final ApproveGameUseCase approveGameUseCase;
    private final SaveAchievementPort saveAchievementPort;
    private final LoadAchievementPort loadAchievementPort;
    private final LoadPlayerStatsPort loadPlayerStatsPort;
    private final SavePlayerStatsPort savePlayerStatsPort;
    private final PlayerAchievementUseCase playerAchievementUseCase;

    public ChessEventListener(RetrieveGameUseCase retrieveGameUseCase, AddGameUseCase addGameUseCase, ApproveGameUseCase approveGameUseCase, SaveAchievementPort saveAchievementPort, LoadAchievementPort loadAchievementPort, LoadPlayerStatsPort loadPlayerStatsPort, SavePlayerStatsPort savePlayerStatsPort, PlayerAchievementUseCase playerAchievementUseCase) {
        this.retrieveGameUseCase = retrieveGameUseCase;
        this.addGameUseCase = addGameUseCase;
        this.approveGameUseCase = approveGameUseCase;
        this.saveAchievementPort = saveAchievementPort;
        this.loadAchievementPort = loadAchievementPort;
        this.loadPlayerStatsPort = loadPlayerStatsPort;
        this.savePlayerStatsPort = savePlayerStatsPort;
        this.playerAchievementUseCase = playerAchievementUseCase;
    }

    @Transactional
    @RabbitListener(queues = ChessRabbitMQConfig.CHESS_EVENTS_QUEUE, id = "gameRegisteredListener")
    public void handleGameRegistered(GameRegisteredMessage message) {
        log.info("Received GAME_REGISTERED event for registrationId: {}", message.getRegistrationId());

        if (message.getRegistrationId() == null) {
            log.warn("Received GAME_REGISTERED event with null registrationId. This might indicate a mapping issue.");
        }

        boolean chessGameExists = retrieveGameUseCase.getAllGames().stream()
                .anyMatch(game -> "Chess".equalsIgnoreCase(game.name()));

        if (chessGameExists) {
            log.info("Game 'Chess' already exists. Skipping registration.");
            return;
        }

        log.info("Registering new game: Chess");

        OwnerId systemOwner = OwnerId.fromString("00000000-0000-0000-0000-000000000000");

        AddGameCommand command = new AddGameCommand(
                systemOwner,
                "Chess",
                message.getFrontendUrl(),
                message.getPictureUrl(),
                "The classic game of strategy and skill.",
                "Standard international chess rules apply. Each player starts with 16 pieces and the goal is to checkmate the opponent's king.",
                2
        );

        Game createdGame = addGameUseCase.addGame(command);
        log.info("Successfully created Game 'Chess' with id: {}", createdGame.id().toString());
        
        approveGameUseCase.approveGame(createdGame.id().id());
        log.info("Auto-approved Game 'Chess'");

        log.info("Registering {} achievements for Chess...", message.getAvailableAchievements().size());
        for (GameRegisteredMessage.AvailableAchievement achievementDto : message.getAvailableAchievements()) {
            boolean achievementExists = loadAchievementPort.findByGameId(createdGame.id().id()).stream()
                    .anyMatch(ach -> achievementDto.getCode().equalsIgnoreCase(ach.name()));

            if (!achievementExists) {
                Achievement achievement = Achievement.create(
                        null,
                        createdGame.id(),
                        achievementDto.getCode(),
                        achievementDto.getDescription(),
                        "{\"type\": \"EXTERNAL\"}"
                );
                saveAchievementPort.save(achievement);
                log.info("Saved new achievement: {}", achievement.name());
            }
        }
        log.info("Chess game and achievements registration complete.");
    }

    @Transactional
    @RabbitListener(queues = ChessRabbitMQConfig.CHESS_EVENTS_QUEUE, id = "gameEndedListener")
    public void handleGameEnded(GameEndedMessage event) {
        log.info("Received GAME_ENDED event for externalGameId: {}", event.getGameId());

        if (event.getWhitePlayerId() == null || event.getBlackPlayerId() == null) {
            log.error("Cannot process game.ended event: Missing player IDs. White: {}, Black: {}", 
                    event.getWhitePlayerId(), event.getBlackPlayerId());
            return;
        }

        Optional<Game> chessGameOptional = retrieveGameUseCase.getAllGames().stream()
                .filter(game -> "Chess".equalsIgnoreCase(game.name()))
                .findFirst();

        if (chessGameOptional.isEmpty()) {
            log.error("Cannot process game.ended event. Game 'Chess' not found in the platform.");
            return;
        }

        GameId chessGameId = chessGameOptional.get().id();

        PlayerGameStats whitePlayerStats = loadPlayerStatsPort.findStats(event.getWhitePlayerId(), chessGameId.toString());
        PlayerGameStats blackPlayerStats = loadPlayerStatsPort.findStats(event.getBlackPlayerId(), chessGameId.toString());

        PlayerId whitePlayerId = PlayerId.fromString(event.getWhitePlayerId().toString());
        PlayerId blackPlayerId = PlayerId.fromString(event.getBlackPlayerId().toString());

        PlayerGameStats updatedWhiteStats;
        PlayerGameStats updatedBlackStats;

        switch (event.getWinner()) {
            case "WHITE":
                log.info("White player ({}) won. Updating stats.", event.getWhitePlayerId());
                updatedWhiteStats = whitePlayerStats.withWin(whitePlayerId, chessGameId, 0, 0, false);
                updatedBlackStats = blackPlayerStats.withLoss(blackPlayerId, chessGameId);
                break;
            case "BLACK":
                log.info("Black player ({}) won. Updating stats.", event.getBlackPlayerId());
                updatedWhiteStats = whitePlayerStats.withLoss(whitePlayerId, chessGameId);
                updatedBlackStats = blackPlayerStats.withWin(blackPlayerId, chessGameId, 0, 0, false);
                break;
            case "DRAW":
                log.info("Game was a draw. Updating stats for both players.");
                updatedWhiteStats = whitePlayerStats.withDraw(whitePlayerId, chessGameId);
                updatedBlackStats = blackPlayerStats.withDraw(blackPlayerId, chessGameId);
                break;
            default:
                log.warn("Unknown winner status: '{}'. No stats will be updated.", event.getWinner());
                return;
        }

        savePlayerStatsPort.save(updatedWhiteStats);
        savePlayerStatsPort.save(updatedBlackStats);

        log.info("Successfully updated player stats for game {}", event.getGameId());
    }

    @Transactional
    @RabbitListener(queues = ChessRabbitMQConfig.CHESS_EVENTS_QUEUE, id = "achievementAcquiredListener")
    public void handleAchievementAcquired(AchievementAcquiredMessage event) {
        log.info("Received ACHIEVEMENT_ACQUIRED event for player {}", event.getPlayerId());

        if (event.getPlayerId() == null) {
            log.error("Cannot process achievement event: playerId is null.");
            return;
        }

        Optional<Game> chessGameOptional = retrieveGameUseCase.getAllGames().stream()
                .filter(game -> "Chess".equalsIgnoreCase(game.name()))
                .findFirst();

        if (chessGameOptional.isEmpty()) {
            log.error("Cannot process achievement event. Game 'Chess' not found in the platform.");
            return;
        }
        Game chessGame = chessGameOptional.get();

        Optional<Achievement> achievementOptional = loadAchievementPort.findByGameId(chessGame.id().id()).stream()
                .filter(ach -> ach.name().equalsIgnoreCase(event.getAchievementType()))
                .findFirst();

        if (achievementOptional.isEmpty()) {
            log.error("Could not find achievement with code '{}' for game 'Chess'", event.getAchievementType());
            return;
        }
        Achievement achievement = achievementOptional.get();

        UnlockAchievementCommand command = new UnlockAchievementCommand(event.getPlayerId(), achievement.id());
        playerAchievementUseCase.unlockAchievement(command);

        log.info("Successfully unlocked achievement '{}' for player {}", achievement.name(), event.getPlayerId());
    }
}
