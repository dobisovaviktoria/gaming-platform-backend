package be.kdg.banditgames.gamesession.adapter.out.lobby;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.gamesession.domain.LobbyTicket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class LobbyJpaAdapterIntegrationTest {

    @Autowired
    private LobbyJpaAdapter sut;

    @Autowired
    private LobbyTicketJpaRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveLobbyTicket() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LobbyTicket ticket = LobbyTicket.create(gameId, playerId);

        //Act
        LobbyTicket savedTicket = sut.save(ticket);
        Optional<LobbyTicket> retrievedTicket = sut.getByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(retrievedTicket.isPresent());
        assertEquals(savedTicket.id(), retrievedTicket.get().id());
        assertEquals(gameId, retrievedTicket.get().gameId());
        assertEquals(playerId, retrievedTicket.get().playerId());
    }

    @Test
    void shouldReturnEmptyWhenTicketNotFound() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        //Act
        Optional<LobbyTicket> result = sut.getByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldGetOldestTicketsExcludingPlayer() throws InterruptedException {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID excludedPlayer = UUID.randomUUID();
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        UUID player3 = UUID.randomUUID();

        sut.save(LobbyTicket.create(gameId, player1));
        Thread.sleep(10);
        sut.save(LobbyTicket.create(gameId, player2));
        Thread.sleep(10);
        sut.save(LobbyTicket.create(gameId, player3));
        Thread.sleep(10);
        sut.save(LobbyTicket.create(gameId, excludedPlayer));

        //Act
        List<LobbyTicket> tickets = sut.getOldestByGameExcludingPlayer(gameId, excludedPlayer, 2);

        //Assert
        assertEquals(2, tickets.size());
        assertFalse(tickets.stream().anyMatch(t -> t.playerId().equals(excludedPlayer)));
    }

    @Test
    void shouldReturnEmptyListWhenNoOtherPlayers() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        sut.save(LobbyTicket.create(gameId, playerId));

        //Act
        List<LobbyTicket> tickets = sut.getOldestByGameExcludingPlayer(gameId, playerId, 3);

        //Assert
        assertTrue(tickets.isEmpty());
    }

    @Test
    void shouldDeleteTicketById() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LobbyTicket ticket = LobbyTicket.create(gameId, playerId);
        LobbyTicket savedTicket = sut.save(ticket);

        //Act
        sut.deleteById(savedTicket.id());
        Optional<LobbyTicket> result = sut.getByGameAndPlayer(gameId, playerId);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteAllTickets() {
        //Arrange
        UUID gameId = UUID.randomUUID();
        sut.save(LobbyTicket.create(gameId, UUID.randomUUID()));
        sut.save(LobbyTicket.create(gameId, UUID.randomUUID()));
        sut.save(LobbyTicket.create(gameId, UUID.randomUUID()));

        //Act
        sut.deleteAll();

        //Assert
        assertEquals(0, repository.count());
    }

    @Test
    void shouldLimitResultsByRequestedAmount() throws InterruptedException {
        //Arrange
        UUID gameId = UUID.randomUUID();
        UUID excludedPlayer = UUID.randomUUID();

        for (int i = 0; i < 10; i++) {
            sut.save(LobbyTicket.create(gameId, UUID.randomUUID()));
            Thread.sleep(5);
        }

        //Act
        List<LobbyTicket> tickets = sut.getOldestByGameExcludingPlayer(gameId, excludedPlayer, 3);

        //Assert
        assertEquals(3, tickets.size());
    }

    @Test
    void shouldOnlyReturnTicketsForSpecificGame() {
        //Arrange
        UUID gameId1 = UUID.randomUUID();
        UUID gameId2 = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        sut.save(LobbyTicket.create(gameId1, UUID.randomUUID()));
        sut.save(LobbyTicket.create(gameId1, UUID.randomUUID()));
        sut.save(LobbyTicket.create(gameId2, UUID.randomUUID()));

        //Act
        List<LobbyTicket> tickets = sut.getOldestByGameExcludingPlayer(gameId1, playerId, 10);

        //Assert
        assertEquals(2, tickets.size());
        assertTrue(tickets.stream().allMatch(t -> t.gameId().equals(gameId1)));
    }
}