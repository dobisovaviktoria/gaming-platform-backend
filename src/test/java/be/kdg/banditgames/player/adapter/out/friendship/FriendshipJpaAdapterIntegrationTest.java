package be.kdg.banditgames.player.adapter.out.friendship;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class FriendshipJpaAdapterIntegrationTest {
    @Autowired
    private FriendshipJpaAdapter sut;
    @Autowired
    private FriendshipJpaRepository friendshipRepository;

    private Friendship testFriendship;
    private PlayerId playerId1;
    private PlayerId playerId2;

    @BeforeEach
    void setUp() {
        playerId1 = PlayerId.generate();
        playerId2 = PlayerId.generate();
        testFriendship = Friendship.createPending(playerId1, playerId2);
        sut.saveFriendship(testFriendship);
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
    }

    @Test
    void shouldFindFriendshipById() {
        //Arrange & Act
        Optional<Friendship> result = sut.findFriendshipById(testFriendship.id());

        //Assert
        assertTrue(result.isPresent());
        assertEquals(testFriendship.id(), result.get().id());
    }

    @Test
    void shouldFindExistingFriendship() {
        //Arrange & Act
        Optional<Friendship> result = sut.findExistingFriendship(playerId1, playerId2);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(playerId1, result.get().requesterId());
    }

    @Test
    void shouldFindAcceptedFriendships() {
        //Arrange
        testFriendship.accept();
        sut.saveFriendship(testFriendship);

        //Act
        List<Friendship> result = sut.findAcceptedFriendshipsForPlayer(playerId1);

        //Assert
        assertEquals(1, result.size());
        assertEquals(FriendshipStatus.ACCEPTED, result.getFirst().status());
    }

    @Test
    void shouldFindPendingRequests() {
        //Arrange & Act
        List<Friendship> result = sut.findPendingFriendRequestsForPlayer(playerId2);

        //Assert
        assertEquals(1, result.size());
        assertEquals(FriendshipStatus.PENDING, result.getFirst().status());
        assertEquals(playerId2, result.getFirst().recipientId());
    }

    @Test
    void shouldSaveFriendship() {
        //Arrange
        PlayerId newPlayerId1 = PlayerId.generate();
        PlayerId newPlayerId2 = PlayerId.generate();
        Friendship newFriendship = Friendship.createPending(newPlayerId1, newPlayerId2);

        //Act
        Friendship saved = sut.saveFriendship(newFriendship);

        //Assert
        assertNotNull(saved.id());
        assertEquals(newPlayerId1, saved.requesterId());
        assertTrue(friendshipRepository.findById(saved.id().value()).isPresent());
    }

    @Test
    void shouldNotFindFriendshipByUnknownId() {
        // Arrange
        FriendshipId unknownId = FriendshipId.generate();

        // Act
        Optional<Friendship> result = sut.findFriendshipById(unknownId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotFindExistingFriendshipForNonExistingPlayers() {
        // Arrange
        PlayerId unknown1 = PlayerId.generate();
        PlayerId unknown2 = PlayerId.generate();

        // Act
        Optional<Friendship> result = sut.findExistingFriendship(unknown1, unknown2);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotIncludePendingWhenLookingForAcceptedFriendships() {
        // Arrange
        // testFriendship is PENDING by default from setup

        // Act
        List<Friendship> result = sut.findAcceptedFriendshipsForPlayer(playerId1);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindFriendshipsInvolvingPlayer() {
        // Arrange
        // testFriendship created in setup

        // Act
        List<Friendship> result = sut.findFriendshipsInvolvingPlayer(playerId1);

        // Assert
        assertEquals(1, result.size());
        assertEquals(testFriendship.id(), result.getFirst().id());
    }

    @Test
    void shouldNotFindPendingRequestsWhenPlayerIsRequester() {
        // Arrange
        // testFriendship is pending but playerId1 is requester, NOT recipient

        // Act
        List<Friendship> result = sut.findPendingFriendRequestsForPlayer(playerId1);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleRejectedFriendshipCorrectly() {
        // Arrange
        testFriendship.reject();
        sut.saveFriendship(testFriendship);

        // Act
        List<Friendship> pending = sut.findPendingFriendRequestsForPlayer(playerId2);
        List<Friendship> accepted = sut.findAcceptedFriendshipsForPlayer(playerId1);

        // Assert
        assertTrue(pending.isEmpty());
        assertTrue(accepted.isEmpty());
        assertEquals(FriendshipStatus.REJECTED,
                sut.findFriendshipById(testFriendship.id()).get().status());
    }

    @Test
    void shouldReturnMultipleAcceptedFriendshipsForPlayer() {
        // Arrange
        PlayerId thirdPlayer = PlayerId.generate();
        Friendship second = Friendship.createPending(playerId1, thirdPlayer);
        second.accept();

        sut.saveFriendship(second);

        testFriendship.accept();
        sut.saveFriendship(testFriendship);

        // Act
        List<Friendship> result = sut.findAcceptedFriendshipsForPlayer(playerId1);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void shouldHandleMultipleFriendshipsWithMixedStatuses() {
        // Arrange
        PlayerId thirdPlayer = PlayerId.generate();
        PlayerId fourthPlayer = PlayerId.generate();

        Friendship pending = Friendship.createPending(thirdPlayer, playerId1);
        Friendship accepted = Friendship.createPending(fourthPlayer, playerId1);
        accepted.accept();

        sut.saveFriendship(pending);
        sut.saveFriendship(accepted);

        // Act
        List<Friendship> pendingResult = sut.findPendingFriendRequestsForPlayer(playerId1);
        List<Friendship> acceptedResult = sut.findAcceptedFriendshipsForPlayer(playerId1);

        // Assert
        assertEquals(1, pendingResult.size());
        assertEquals(thirdPlayer, pendingResult.getFirst().requesterId());
        assertEquals(1, acceptedResult.size());
        assertEquals(fourthPlayer, acceptedResult.getFirst().requesterId());
    }

    @Test
    void shouldNotBreakWhenNoFriendshipsExistForPlayer() {
        // Arrange
        PlayerId newPlayer = PlayerId.generate();
        friendshipRepository.deleteAll(); // remove all friendships

        // Act
        List<Friendship> pending = sut.findPendingFriendRequestsForPlayer(newPlayer);
        List<Friendship> accepted = sut.findAcceptedFriendshipsForPlayer(newPlayer);
        List<Friendship> involving = sut.findFriendshipsInvolvingPlayer(newPlayer);

        // Assert
        assertTrue(pending.isEmpty());
        assertTrue(accepted.isEmpty());
        assertTrue(involving.isEmpty());
    }
}
