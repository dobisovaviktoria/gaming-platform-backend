package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.port.in.commands.EvaluateAchievementsCommand;

public interface EvaluateAchievementsUseCase {
    void evaluateAchievements(EvaluateAchievementsCommand command);
}
