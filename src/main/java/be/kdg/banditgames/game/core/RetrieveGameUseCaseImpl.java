package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.RetrieveGameUseCase;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class RetrieveGameUseCaseImpl implements RetrieveGameUseCase {
    
    private final LoadGamePort loadGamePort;
    
    public RetrieveGameUseCaseImpl(LoadGamePort loadGamePort) {
        this.loadGamePort = loadGamePort;
    }

    @Override
    @Transactional
    public List<Game> getAllGames() {
        return loadGamePort.findAll();
    }

    @Override
    @Transactional
    public List<Game> getAllApprovedGames() {
        return loadGamePort.findAllApproved();
    }

    @Override
    @Transactional
    public List<Game> getAllNonApprovedGames() {
        return loadGamePort.findAllNotApproved();
    }
    
    @Override
    @Transactional
    public Optional<Game> getGameById(UUID gameId) {
        UUID id = UUID.fromString(gameId.toString());
        return loadGamePort.findById(id);
    }
}
