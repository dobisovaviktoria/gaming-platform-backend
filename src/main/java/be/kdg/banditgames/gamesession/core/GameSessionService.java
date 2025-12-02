package be.kdg.banditgames.gamesession.core;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import be.kdg.banditgames.gamesession.port.in.CompleteGameSessionUseCase;
import be.kdg.banditgames.gamesession.port.out.GameSessionEventPublisherPort;
import be.kdg.banditgames.gamesession.port.out.GameSessionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GameSessionService implements CompleteGameSessionUseCase {

    private final GameSessionRepositoryPort sessionRepo;
    private final GameSessionEventPublisherPort eventPublisher;

    public GameSessionService(GameSessionRepositoryPort sessionRepo,
                              GameSessionEventPublisherPort eventPublisher) {
        this.sessionRepo = sessionRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void createGameSession(GameSession session) {
        sessionRepo.save(session);
    }


    @Override
    @Transactional
    public void completeSession(UUID sessionId, UUID winnerId) {
        GameSession session = sessionRepo.findById(GameSessionId.from(sessionId))
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        GameSessionCompletedEvent event = session.complete(winnerId);
        sessionRepo.save(session);
        eventPublisher.publishSessionCompleted(event);
    }
}
