package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.GeneratedData;
import be.kdg.banditgames.game.port.in.RetrieveGeneratedDataUseCase;
import be.kdg.banditgames.game.port.out.LoadGeneratedDataPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetrieveGeneratedDataUseCaseImpl implements RetrieveGeneratedDataUseCase {

    private final LoadGeneratedDataPort loadGeneratedData;

    public RetrieveGeneratedDataUseCaseImpl(LoadGeneratedDataPort loadGeneratedData) {
        this.loadGeneratedData = loadGeneratedData;
    }

    @Override
    public List<GeneratedData> retrieve() {
        return loadGeneratedData.loadGeneratedData();
    }
}
