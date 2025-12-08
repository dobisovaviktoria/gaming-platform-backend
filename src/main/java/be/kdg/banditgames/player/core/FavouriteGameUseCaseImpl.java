package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.port.in.FavouriteGameUseCase;
import be.kdg.banditgames.player.port.in.commands.AddFavoriteGameCommand;
import be.kdg.banditgames.player.port.in.commands.RemoveFavoriteGameCommand;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FavouriteGameUseCaseImpl implements FavouriteGameUseCase {
    private final LoadPlayerPort loadPlayerPort;
    private final SavePlayerPort savePlayerPort;

    public FavouriteGameUseCaseImpl(LoadPlayerPort loadPlayerPort, SavePlayerPort savePlayerPort) {
        this.loadPlayerPort = loadPlayerPort;
        this.savePlayerPort = savePlayerPort;
    }

    @Override
    public void addFavoriteGame(AddFavoriteGameCommand command) {
        Player player = loadPlayerPort.findByPlayerId(command.playerId())
                .orElseThrow(() -> new PlayerNotFoundException(command.playerId()));

        player.addFavoriteGame(command.gameId());
        savePlayerPort.updatePlayer(player);
    }

    @Override
    public void removeFavoriteGame(RemoveFavoriteGameCommand command) {
        Player player = loadPlayerPort.findByPlayerId(command.playerId())
                .orElseThrow(() -> new PlayerNotFoundException(command.playerId()));

        player.removeFavoriteGame(command.gameId());

        savePlayerPort.updatePlayer(player);
    }
}
