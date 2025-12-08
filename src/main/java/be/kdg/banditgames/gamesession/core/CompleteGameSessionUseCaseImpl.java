package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionCommand;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.out.LoadGameSessionPort;
import be.kdg.banditgames.gamesession.port.out.PublishGameSessionEventPort;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.port.out.SaveGameSessionPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CompleteGameSessionUseCaseImpl implements CompleteGameSessionUseCase {

    private final LoadGameSessionPort loadGameSessionPort;
    private final SaveGameSessionPort saveGameSessionPort;
    private final PublishGameSessionEventPort publishGameSessionEventPort;

    public CompleteGameSessionUseCaseImpl(LoadGameSessionPort loadGameSessionPort, PublishGameSessionEventPort publishGameSessionEventPort,  SaveGameSessionPort saveGameSessionPort) {
        this.loadGameSessionPort = loadGameSessionPort;
        this.publishGameSessionEventPort = publishGameSessionEventPort;
        this.saveGameSessionPort = saveGameSessionPort;
    }

    @Override
    @Transactional
    public void completeSession(CompleteGameSessionCommand command) {
        GameSession session = loadGameSessionPort.getById(GameSessionId.from(command.sessionId()))
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + command.sessionId()));

        var completedEvent = session.complete(command.winnerId());
        saveGameSessionPort.save(session);
        publishGameSessionEventPort.publishSessionCompleted(completedEvent);
    }
}
