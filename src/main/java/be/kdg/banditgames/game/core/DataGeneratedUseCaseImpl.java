package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.GeneratedData;
import be.kdg.banditgames.game.port.in.DataGeneratedUseCase;
import be.kdg.banditgames.game.port.out.SaveGeneratedDataPort;
import be.kdg.banditgames.messaging.DataGeneratedMessage;
import org.springframework.stereotype.Service;

@Service
public class DataGeneratedUseCaseImpl implements DataGeneratedUseCase {

    final SaveGeneratedDataPort saveGeneratedDataPort;

    public DataGeneratedUseCaseImpl(SaveGeneratedDataPort saveGeneratedDataPort) {
        this.saveGeneratedDataPort = saveGeneratedDataPort;
    }

    @Override
    public void saveGeneratedData(DataGeneratedMessage message) {
        System.out.println(message.path());
        GeneratedData generatedData = GeneratedData.create(message.wins(), message.draws(), message.losses(), message.game(), message.path(), message.player1(), message.player2());
        saveGeneratedDataPort.save(generatedData);
    }
}
