package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.messaging.DataGeneratedMessage;

public interface DataGeneratedUseCase {
    void saveGeneratedData(DataGeneratedMessage message);
}
