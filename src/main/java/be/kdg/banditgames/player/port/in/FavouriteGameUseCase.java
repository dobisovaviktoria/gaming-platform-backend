package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.port.in.commands.AddFavoriteGameCommand;
import be.kdg.banditgames.player.port.in.commands.RemoveFavoriteGameCommand;

public interface FavouriteGameUseCase {
    void addFavoriteGame(AddFavoriteGameCommand command);
    void removeFavoriteGame(RemoveFavoriteGameCommand command);
}
