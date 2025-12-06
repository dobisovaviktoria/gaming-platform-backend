package be.kdg.banditgames.gamesession.port.in;

import java.util.UUID;

public interface CompleteGameSessionUseCase {
    void completeSession(CompleteGameSessionCommand command);
}
