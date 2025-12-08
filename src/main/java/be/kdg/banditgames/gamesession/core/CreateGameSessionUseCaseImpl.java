package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.port.in.CreateGameSessionCommand;
import be.kdg.banditgames.gamesession.port.in.CreateGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateGameSessionUseCaseImpl implements CreateGameSessionUseCase {

    private final SaveGameSessionPort saveGameSessionPort;

    public CreateGameSessionUseCaseImpl(SaveGameSessionPort saveGameSessionPort) {
        this.saveGameSessionPort = saveGameSessionPort;
    }

    @Override
    @Transactional
    public GameSession createSession(CreateGameSessionCommand command) {
        GameSession session = GameSession.create(command.gameId(), command.playerIds());
        return saveGameSessionPort.save(session);
    }
}
