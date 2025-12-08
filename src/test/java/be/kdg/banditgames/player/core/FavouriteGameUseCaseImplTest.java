package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import be.kdg.banditgames.player.port.in.commands.AddFavoriteGameCommand;
import be.kdg.banditgames.player.port.in.commands.GetCurrentUserCommand;
import be.kdg.banditgames.player.port.in.commands.RemoveFavoriteGameCommand;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavouriteGameUseCaseImplTest {
    @Mock
    private LoadPlayerPort loadPlayerPort;
    @Mock
    private SavePlayerPort savePlayerPort;

    private FavouriteGameUseCaseImpl sut;

    @BeforeEach
    void setUp() {
        sut = new FavouriteGameUseCaseImpl(loadPlayerPort, savePlayerPort);
    }

    @Test
    void shouldAddFavoriteGame() {
        //Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        Player player = Player.create(new Username("Test"), new Email("test@example.com"));

        when(loadPlayerPort.findByPlayerId(playerId)).thenReturn(Optional.of(player));

        //Act
        sut.addFavoriteGame(new AddFavoriteGameCommand(playerId, gameId));

        //Assert
        assertTrue(player.favoriteGames().contains(gameId));
        verify(savePlayerPort, times(1)).updatePlayer(player);
    }

    @Test
    void shouldRemoveFavoriteGame() {
        //Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        Player player = Player.create(new Username("Test"), new Email("test@example.com"));
        player.addFavoriteGame(gameId);

        when(loadPlayerPort.findByPlayerId(playerId)).thenReturn(Optional.of(player));

        //Act
        sut.removeFavoriteGame(new RemoveFavoriteGameCommand(playerId, gameId));

        //Assert
        assertFalse(player.favoriteGames().contains(gameId));
        verify(savePlayerPort, times(1)).updatePlayer(player);
    }

    @Test
    void shouldThrowExceptionWhenPlayerNotFound() {
        //Arrange
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());

        when(loadPlayerPort.findByPlayerId(playerId)).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows(PlayerNotFoundException.class,
                () -> sut.addFavoriteGame(new AddFavoriteGameCommand(playerId, gameId)));
    }
}
