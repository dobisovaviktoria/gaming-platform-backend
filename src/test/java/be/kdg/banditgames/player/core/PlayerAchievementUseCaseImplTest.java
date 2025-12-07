package be.kdg.banditgames.player.core;

import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerAchievementPort;
import be.kdg.banditgames.player.port.out.SavePlayerAchievementPort;
import be.kdg.banditgames.player.port.in.commands.UnlockAchievementCommand;
import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerAchievementUseCaseImplTest {
    @Mock
    private LoadPlayerAchievementPort loadPort;
    @Mock
    private SavePlayerAchievementPort savePort;
    @Mock
    private LoadAchievementPort achievementPort;

    private PlayerAchievementUseCaseImpl sut;

    @BeforeEach
    void setUp() {
        sut = new PlayerAchievementUseCaseImpl(loadPort, savePort, achievementPort);
    }

    @Test
    void shouldGetAchievementsForGame() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        List<Achievement> achievements = List.of();
        when(achievementPort.findByGameId(gameId)).thenReturn(achievements);

        //Act
        List<Achievement> result = sut.getAchievementsForGame(gameId);

        //Assert
        assertEquals(0, result.size());
        verify(achievementPort, times(1)).findByGameId(gameId);
    }

    @Test
    void shouldGetPlayerProgress() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        PlayerId playerIdObj = new PlayerId(playerId);
        List<PlayerAchievementProgress> progress = List.of();
        when(loadPort.findByPlayerId(playerIdObj)).thenReturn(progress);

        //Act
        List<PlayerAchievementProgress> result = sut.getPlayerProgress(playerId);

        //Assert
        assertEquals(0, result.size());
        verify(loadPort, times(1)).findByPlayerId(playerIdObj);
    }

    @Test
    void shouldUnlockAchievement() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        GameId gameId = new GameId(UUID.randomUUID());
        UnlockAchievementCommand command = new UnlockAchievementCommand(playerId, achievementId);

        when(achievementPort.findById(achievementId)).thenReturn(Optional.of(Achievement.create(UUID.randomUUID(), gameId, "Test", "Description", "{\"type\":\"WINS_COUNT\",\"threshold\":5}")));
        when(loadPort.findByPlayerIdAndAchievementId(any(), anyString())).thenReturn(Optional.empty());
        when(savePort.save(any(PlayerAchievementProgress.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        sut.unlockAchievement(command);

        //Assert
        verify(achievementPort, times(1)).findById(achievementId);
        verify(savePort, times(1)).save(any(PlayerAchievementProgress.class));
    }

    @Test
    void shouldThrowExceptionWhenAchievementNotFound() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();
        UnlockAchievementCommand command = new UnlockAchievementCommand(playerId, achievementId);

        when(achievementPort.findById(achievementId)).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.unlockAchievement(command));
    }
}
