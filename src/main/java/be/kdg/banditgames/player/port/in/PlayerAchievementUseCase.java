package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.port.in.commands.UnlockAchievementCommand;

import java.util.List;
import java.util.UUID;

public interface PlayerAchievementUseCase {
    List<Achievement> getAchievementsForGame(UUID gameId);
    List<PlayerAchievementProgress> getPlayerProgress(UUID playerId);
    void unlockAchievement(UnlockAchievementCommand command);
}
