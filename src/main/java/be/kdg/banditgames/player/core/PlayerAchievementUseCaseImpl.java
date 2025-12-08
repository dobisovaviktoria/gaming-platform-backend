package be.kdg.banditgames.player.core;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.PlayerAchievementUseCase;
import be.kdg.banditgames.player.port.in.commands.UnlockAchievementCommand;
import be.kdg.banditgames.player.port.out.LoadPlayerAchievementPort;
import be.kdg.banditgames.player.port.out.SavePlayerAchievementPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PlayerAchievementUseCaseImpl implements PlayerAchievementUseCase {

    private final LoadPlayerAchievementPort loadPort;
    private final SavePlayerAchievementPort savePort;
    private final LoadAchievementPort achievementPort;

    public PlayerAchievementUseCaseImpl(
            LoadPlayerAchievementPort loadPort,
            SavePlayerAchievementPort savePort,
            LoadAchievementPort achievementPort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
        this.achievementPort = achievementPort;
    }

    @Override
    public List<Achievement> getAchievementsForGame(UUID gameId) {
        return achievementPort.findByGameId(gameId);
    }

    @Override
    public List<PlayerAchievementProgress> getPlayerProgress(UUID playerId) {
        return loadPort.findByPlayerId(new PlayerId(playerId));
    }

    @Override
    public void unlockAchievement(UnlockAchievementCommand command) {
        // ensure achievement exists
        achievementPort.findById(command.achievementId())
                .orElseThrow(() -> new IllegalArgumentException("Achievement not found"));

        var pid = new PlayerId(command.playerId());

        // load progress or create new
        var progress = loadPort
                .findByPlayerIdAndAchievementId(pid, command.achievementId().toString())
                .orElse(PlayerAchievementProgress.newProgress(pid, command.achievementId().toString()));

        progress.unlock();
        savePort.save(progress);
    }
}
