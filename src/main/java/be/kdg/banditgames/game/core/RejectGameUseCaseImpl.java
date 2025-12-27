package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.ApproveGameUseCase;
import be.kdg.banditgames.game.port.in.RejectGameUseCase;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import be.kdg.banditgames.game.port.out.SaveGamePort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class RejectGameUseCaseImpl implements RejectGameUseCase {

    private final LoadGamePort loadGamePort;
    private final SaveGamePort saveGamePort;

    public RejectGameUseCaseImpl(LoadGamePort loadGamePort, SaveGamePort saveGamePort) {
        this.loadGamePort = loadGamePort;
        this.saveGamePort = saveGamePort;
    }

    @Override
    public void rejectGame(UUID gameId) {
        Optional<Game> optionalGame = loadGamePort.findById(gameId);
        if (optionalGame.isEmpty()) return;
        Game game = optionalGame.get();
        saveGamePort.delete(game);
    }
}
