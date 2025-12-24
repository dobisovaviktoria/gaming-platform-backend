package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.GeneratedData;

import java.util.List;

public interface RetrieveGeneratedDataUseCase {
    List<GeneratedData> retrieve();
}
