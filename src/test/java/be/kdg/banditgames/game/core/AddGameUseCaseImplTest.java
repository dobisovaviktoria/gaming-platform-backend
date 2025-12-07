package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;
import be.kdg.banditgames.game.port.out.SaveGamePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddGameUseCaseImplTest {

    @Mock
    private SaveGamePort saveGamePort;

    @InjectMocks
    private AddGameUseCaseImpl sut;

    @Test
    void shouldAddGame() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        AddGameCommand command = new AddGameCommand(
                owner,
                "Chess",
                "https://example.com/chess",
                "https://example.com/chess.png",
                "Classic game",
                "Standard rules",
                2
        );

        Game expectedGame = Game.create(
                owner,
                "Chess",
                "https://example.com/chess",
                "https://example.com/chess.png",
                "Classic game",
                "Standard rules",
                2
        );

        when(saveGamePort.save(any(Game.class))).thenReturn(expectedGame);

        //Act
        Game result = sut.addGame(command);

        //Assert
        assertNotNull(result);
        assertEquals("Chess", result.name());
        assertEquals(owner, result.owner());
        assertEquals(2, result.maxPlayers());
        verify(saveGamePort, times(1)).save(any(Game.class));
    }

    @Test
    void shouldCallSavePortExactlyOnce() {
        //Arrange
        OwnerId owner = new OwnerId(UUID.randomUUID());
        AddGameCommand command = new AddGameCommand(
                owner,
                "Poker",
                "https://example.com/poker",
                null,
                null,
                null,
                8
        );

        Game game = Game.create(owner, "Poker", "https://example.com/poker", null, null, null, 8);
        when(saveGamePort.save(any(Game.class))).thenReturn(game);

        //Act
        sut.addGame(command);

        //Assert
        verify(saveGamePort, times(1)).save(any(Game.class));
    }
}
