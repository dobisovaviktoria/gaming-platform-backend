package be.kdg.banditgames.gamesession.adapter.out;

import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsRepository;
import be.kdg.banditgames.gamesession.adapter.out.gameSession.GameSessionEntity;
import be.kdg.banditgames.gamesession.adapter.out.gameSession.GameSessionJpaRepository;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GameSessionJpaAdapterTest {

    @Mock
    private GameSessionJpaRepository sessionRepo;

    @Mock
    private SessionPlayerStatsRepository statsRepo;

    @InjectMocks
    private LoadGameSessionJpaAdapter adapter;

    @Test
    void saveShouldPersistSessionAndStats() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        GameSession session = GameSession.create("game1", List.of(playerId));

        GameSessionEntity entity = new GameSessionEntity();
        entity.setId(session.id().value());
        entity.setGameId(session.gameId());
        entity.setPlayerIds(session.playerIds());
        entity.setStartedAt(session.startedAt());
        entity.setStatus(session.status());

        when(sessionRepo.save(any())).thenReturn(entity);

        // Act
        GameSession saved = adapter.save(session);

        // Assert
        assertThat(saved.id()).isEqualTo(session.id());
        verify(sessionRepo).save(any());
        verify(statsRepo, times(session.playerIds().size())).save(any());
    }

    @Test
    void findByIdShouldReturnDomainSession() {
        // Arrange
        UUID id = UUID.randomUUID();
        GameSessionEntity entity = new GameSessionEntity();
        entity.setId(id);
        entity.setGameId("game1");
        entity.setPlayerIds(List.of(UUID.randomUUID()));
        entity.setStartedAt(LocalDateTime.now());
        entity.setStatus(be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus.IN_PROGRESS);

        when(sessionRepo.findById(id)).thenReturn(Optional.of(entity));
        when(statsRepo.findBySessionId(id)).thenReturn(List.of());

        // Act
        Optional<GameSession> result = adapter.loadById(GameSessionId.from(id));

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().id().value()).isEqualTo(id);
    }

    @Test
    void findByIdShouldReturnEmptyWhenNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(sessionRepo.findById(id)).thenReturn(Optional.empty());

        // Act
        Optional<GameSession> result = adapter.loadById(GameSessionId.from(id));

        // Assert
        assertThat(result).isEmpty();
    }
}