package be.kdg.banditgames.player.core;

import be.kdg.banditgames.game.port.in.commands.EvaluateAchievementsCommand;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.messaging.GameCompletionMessage;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
    public void recordGameCompletion(GameCompletionMessage message) {
        UUID gameId = UUID.fromString(message.gameId());

        if (message.isDraw()) {
            UUID playerXId = UUID.fromString(message.playerXId());
            UUID playerOId = UUID.fromString(message.playerOId());

            PlayerGameStats statsX = loadStatsPort.findStats(playerXId, gameId.toString());
            PlayerGameStats updatedX = statsX.withDraw(PlayerId.fromString(playerXId.toString()), GameId.fromString(gameId.toString()));
            saveStatsPort.save(updatedX);

            PlayerGameStats statsO = loadStatsPort.findStats(playerOId, gameId.toString());
            PlayerGameStats updatedO = statsO.withDraw(PlayerId.fromString(playerOId.toString()), GameId.fromString(gameId.toString()));
            saveStatsPort.save(updatedO);

        } else if (message.winnerId() != null && message.loserId() != null) {
            UUID winnerId = UUID.fromString(message.winnerId());
            UUID loserId = UUID.fromString(message.loserId());

            // Winner
            PlayerGameStats winnerStats = loadStatsPort.findStats(winnerId, gameId.toString());
            PlayerGameStats updatedWinner = winnerStats.withWin(
                    PlayerId.fromString(winnerId.toString()),
                    GameId.fromString(gameId.toString()),
                    (Integer) message.winnerStats().get("score"),
                    (Integer) message.winnerStats().get("kills"),
                    (Boolean) message.winnerStats().get("isPerfect")
            );
            saveStatsPort.save(updatedWinner);

            evaluateAchievements.evaluateAchievements(
                    new EvaluateAchievementsCommand(winnerId, gameId, updatedWinner)
            );

            // Loser
            PlayerGameStats loserStats = loadStatsPort.findStats(loserId, gameId.toString());
            PlayerGameStats updatedLoser = loserStats.withLoss(
                    PlayerId.fromString(loserId.toString()),
                    GameId.fromString(gameId.toString())
            );
            saveStatsPort.save(updatedLoser);
        }
    }

    @Override
    public PlayerGameStats getStats(UUID playerId, String gameId) {
        return loadStatsPort.findStats(playerId, gameId);
    }

    @Override
    public List<PlayerGameStats> getAllStats(UUID playerID){
        return loadStatsPort.findAllStats(playerID);
    }
}
