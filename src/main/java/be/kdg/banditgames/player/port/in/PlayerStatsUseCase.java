package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.port.in.commands.RecordDrawCommand;
import be.kdg.banditgames.player.port.in.commands.RecordLossCommand;
import be.kdg.banditgames.player.port.in.commands.RecordWinCommand;
import be.kdg.banditgames.player.port.in.commands.UpdatePlayerStatsCommand;

import java.util.UUID;

public interface PlayerStatsUseCase {
    PlayerGameStats getStats(UUID playerId, String gameId);
    void recordWin(RecordWinCommand command);
    void recordLoss(RecordLossCommand command);
    void recordDraw(RecordDrawCommand command);
    void recordGameResult(UpdatePlayerStatsCommand command);
}
