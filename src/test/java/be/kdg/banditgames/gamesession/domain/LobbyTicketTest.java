package be.kdg.banditgames.gamesession.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LobbyTicketTest {

    @Test
    void shouldCreateLobbyTicket() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        //Act
        LobbyTicket ticket = LobbyTicket.create(gameId, playerId);

        //Assert
        assertNotNull(ticket);
        assertNotNull(ticket.id());
        assertEquals(gameId, ticket.gameId());
        assertEquals(playerId, ticket.playerId());
        assertNotNull(ticket.joinedAt());
    }

    @Test
    void shouldGenerateUniqueIds() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        //Act
        LobbyTicket ticket1 = LobbyTicket.create(gameId, playerId);
        LobbyTicket ticket2 = LobbyTicket.create(gameId, playerId);

        //Assert
        assertNotEquals(ticket1.id(), ticket2.id());
    }

    @Test
    void shouldReconstituteTicket() {
        //Arrange
        UUID id = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDateTime joinedAt = LocalDateTime.now().minusMinutes(5);

        //Act
        LobbyTicket ticket = LobbyTicket.reconstitute(id, gameId, playerId, joinedAt);

        //Assert
        assertEquals(id, ticket.id());
        assertEquals(gameId, ticket.gameId());
        assertEquals(playerId, ticket.playerId());
        assertEquals(joinedAt, ticket.joinedAt());
    }

    @Test
    void shouldSetJoinedAtToCurrentTime() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        //Act
        LobbyTicket ticket = LobbyTicket.create(gameId, playerId);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        //Assert
        assertTrue(ticket.joinedAt().isAfter(before));
        assertTrue(ticket.joinedAt().isBefore(after));
    }
}