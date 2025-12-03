package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.player.port.in.PlayerStatsUseCase;
import be.kdg.banditgames.player.port.in.commands.UpdatePlayerStatsCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
public class GameSessionCompletedEventListener {
    private static final Logger log = LoggerFactory.getLogger(GameSessionCompletedEventListener.class);

    private final PlayerStatsUseCase playerStatsUseCase;

    public GameSessionCompletedEventListener(PlayerStatsUseCase playerStatsUseCase) {
        this.playerStatsUseCase = playerStatsUseCase;
    }

    @EventListener
    public void handle(GameSessionCompletedEvent event) {
        log.info("Processing game completion for player {} in game {}",
                event.winnerId(), event.gameId());

        UpdatePlayerStatsCommand command = new UpdatePlayerStatsCommand(
                event.winnerId(),
                event.gameId(),
                (Integer) event.winnerStats().get("score"),
                (Integer) event.winnerStats().get("kills"),
                (Boolean) event.winnerStats().get("isPerfect")
        );

        playerStatsUseCase.recordGameResult(command);

        log.info("Game stats updated and achievements evaluated for player {} in game {}",
                event.winnerId(), event.gameId());
    }
}
