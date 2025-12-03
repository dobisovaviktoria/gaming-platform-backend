package be.kdg.banditgames.player.core;

import be.kdg.banditgames.game.port.in.EvaluateAchievementsCommand;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import be.kdg.banditgames.player.port.in.commands.RecordDrawCommand;
import be.kdg.banditgames.player.port.in.commands.RecordLossCommand;
import be.kdg.banditgames.player.port.in.commands.RecordWinCommand;
import be.kdg.banditgames.player.port.in.commands.UpdatePlayerStatsCommand;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PlayerStatsUseCaseImpl implements PlayerStatsUseCase {

    private final LoadPlayerStatsPort loadStatsPort;
    private final SavePlayerStatsPort saveStatsPort;
    private final EvaluateAchievementsUseCase evaluateAchievements;

    public PlayerStatsUseCaseImpl(LoadPlayerStatsPort loadStatsPort,
                                  SavePlayerStatsPort saveStatsPort,
                                  EvaluateAchievementsUseCase evaluateAchievements) {
        this.loadStatsPort = loadStatsPort;
        this.saveStatsPort = saveStatsPort;
        this.evaluateAchievements = evaluateAchievements;
    }

    @Override
    public void recordWin(RecordWinCommand command) {
        var playerId = new PlayerId(command.playerId());
        var gameId = new GameId(UUID.fromString(command.gameId()));
        var stats = loadStatsPort.findStats(command.playerId(), command.gameId());

        stats = stats.withWin(playerId, gameId, command.score(), command.kills(), command.perfect());
        saveStatsPort.save(stats);
    }

    @Override
    public void recordLoss(RecordLossCommand command) {
        var playerId = new PlayerId(command.playerId());
        var gameId = new GameId(UUID.fromString(command.gameId()));
        var stats = loadStatsPort.findStats(command.playerId(), command.gameId());

        stats = stats.withLoss(playerId, gameId);
        saveStatsPort.save(stats);
    }

    @Override
    public void recordDraw(RecordDrawCommand command) {
        var playerId = new PlayerId(command.playerId());
        var gameId = new GameId(UUID.fromString(command.gameId()));
        var stats = loadStatsPort.findStats(command.playerId(), command.gameId());

        stats = stats.withDraw(playerId, gameId);
        saveStatsPort.save(stats);
    }

    @Override
    public void recordGameResult(UpdatePlayerStatsCommand command) {
        PlayerId playerId = PlayerId.fromString(command.playerId().toString());
        GameId gameId = GameId.fromString(command.gameId());
        PlayerGameStats currentStats = loadStatsPort.findStats(command.playerId(), command.gameId());

        PlayerGameStats updatedStats = currentStats.withWin(playerId, gameId, command.score(), command.kills(), command.isPerfect());

        saveStatsPort.save(updatedStats);

        EvaluateAchievementsCommand evalCommand = new EvaluateAchievementsCommand(
                command.playerId(),
                java.util.UUID.fromString(command.gameId()),
                updatedStats
        );
        evaluateAchievements.evaluateAchievements(evalCommand);
    }


    @Override
    public PlayerGameStats getStats(UUID playerId, String gameId) {
        return loadStatsPort.findStats(playerId, gameId);
    }
}
