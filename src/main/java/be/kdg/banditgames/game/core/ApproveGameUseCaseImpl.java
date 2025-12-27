package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.adapter.out.game.GameJpaAdapter;
import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.ApproveGameUseCase;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import be.kdg.banditgames.game.port.out.SaveGamePort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class ApproveGameUseCaseImpl implements ApproveGameUseCase {

    private final LoadGamePort loadGamePort;
    private final SaveGamePort saveGamePort;

    public ApproveGameUseCaseImpl(LoadGamePort loadGamePort, SaveGamePort saveGamePort) {
        this.loadGamePort = loadGamePort;
        this.saveGamePort = saveGamePort;
    }

    @Override
    public Game approveGame(UUID gameId) {
        Optional<Game> optionalGame = loadGamePort.findById(gameId);
        if (optionalGame.isEmpty()) return null;
        Game game = optionalGame.get();
        game.approveGame();
        saveGamePort.save(game);
        return game;
    }
}
