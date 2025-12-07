package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.valueobject.FriendshipId;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.commands.*;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SaveFriendshipPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FriendshipRequestUseCaseImplTest {
    @Mock
    private LoadPlayerPort loadPlayerPort;
    @Mock
    private LoadFriendshipPort loadFriendshipPort;
    @Mock
    private SaveFriendshipPort saveFriendshipPort;

    private FriendshipRequestUseCaseImpl sut;

    @BeforeEach
    void setUp() {
        sut = new FriendshipRequestUseCaseImpl(loadPlayerPort, loadFriendshipPort, saveFriendshipPort);
    }

    @Test
    void shouldSendFriendRequest() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(loadPlayerPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(loadPlayerPort.existsPlayerWithId(recipientId)).thenReturn(true);
        when(loadFriendshipPort.findExistingFriendship(requesterId, recipientId)).thenReturn(Optional.empty());
        when(saveFriendshipPort.saveFriendship(any(Friendship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Friendship result = sut.sendFriendRequest(command);

        //Assert
        assertEquals(requesterId, result.requesterId());
        assertEquals(recipientId, result.recipientId());
        assertEquals(FriendshipStatus.PENDING, result.status());
        verify(saveFriendshipPort, times(1)).saveFriendship(any(Friendship.class));
    }

    @Test
    void shouldNotSendRequestToNonExistentRequester() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(loadPlayerPort.existsPlayerWithId(requesterId)).thenReturn(false);

        //Act & Assert
        assertThrows(PlayerNotFoundException.class, () -> sut.sendFriendRequest(command));
    }

    @Test
    void shouldNotSendRequestToNonExistentRecipient() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);

        when(loadPlayerPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(loadPlayerPort.existsPlayerWithId(recipientId)).thenReturn(false);

        //Act & Assert
        assertThrows(PlayerNotFoundException.class, () -> sut.sendFriendRequest(command));
    }

    @Test
    void shouldNotSendRequestToSelf() {
        //Arrange
        PlayerId playerId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(playerId, playerId);

        when(loadPlayerPort.existsPlayerWithId(playerId)).thenReturn(true);

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.sendFriendRequest(command));
    }

    @Test
    void shouldNotSendRequestWhenPendingFriendshipExists() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        SendFriendRequestCommand command = new SendFriendRequestCommand(requesterId, recipientId);
        Friendship existingFriendship = Friendship.createPending(requesterId, recipientId);

        when(loadPlayerPort.existsPlayerWithId(requesterId)).thenReturn(true);
        when(loadPlayerPort.existsPlayerWithId(recipientId)).thenReturn(true);
        when(loadFriendshipPort.findExistingFriendship(requesterId, recipientId)).thenReturn(Optional.of(existingFriendship));

        //Act & Assert
        assertThrows(FriendshipAlreadyExistsException.class, () -> sut.sendFriendRequest(command));
    }

    @Test
    void shouldAcceptFriendRequest() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        Friendship friendship = Friendship.createPending(requesterId, recipientId);
        FriendshipId friendshipId = friendship.id();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, recipientId);

        when(loadFriendshipPort.findFriendshipById(friendshipId)).thenReturn(Optional.of(friendship));
        when(saveFriendshipPort.saveFriendship(any(Friendship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Friendship result = sut.acceptFriendRequest(command);

        //Assert
        assertEquals(FriendshipStatus.ACCEPTED, result.status());
        verify(saveFriendshipPort, times(1)).saveFriendship(any(Friendship.class));
    }

    @Test
    void shouldNotAcceptNonExistentFriendship() {
        //Arrange
        FriendshipId friendshipId = FriendshipId.generate();
        PlayerId playerId = PlayerId.generate();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, playerId);

        when(loadFriendshipPort.findFriendshipById(friendshipId)).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows(Exception.class, () -> sut.acceptFriendRequest(command));
    }

    @Test
    void shouldNotAcceptIfNotRecipient() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        PlayerId wrongPlayerId = PlayerId.generate();
        Friendship friendship = Friendship.createPending(requesterId, recipientId);
        FriendshipId friendshipId = friendship.id();
        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(friendshipId, wrongPlayerId);

        when(loadFriendshipPort.findFriendshipById(friendshipId)).thenReturn(Optional.of(friendship));

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.acceptFriendRequest(command));
    }

    @Test
    void shouldRejectFriendRequest() {
        //Arrange
        PlayerId requesterId = PlayerId.generate();
        PlayerId recipientId = PlayerId.generate();
        Friendship friendship = Friendship.createPending(requesterId, recipientId);
        FriendshipId friendshipId = friendship.id();
        RejectFriendRequestCommand command = new RejectFriendRequestCommand(friendshipId, recipientId);

        when(loadFriendshipPort.findFriendshipById(friendshipId)).thenReturn(Optional.of(friendship));
        when(saveFriendshipPort.saveFriendship(any(Friendship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Friendship result = sut.rejectFriendRequest(command);

        //Assert
        assertEquals(FriendshipStatus.REJECTED, result.status());
        verify(saveFriendshipPort, times(1)).saveFriendship(any(Friendship.class));
    }

    @Test
    void shouldBlockPlayer() {
        //Arrange
        PlayerId blockerId = PlayerId.generate();
        PlayerId blockedId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(blockerId, blockedId);

        when(loadPlayerPort.existsPlayerWithId(blockerId)).thenReturn(true);
        when(loadPlayerPort.existsPlayerWithId(blockedId)).thenReturn(true);
        when(loadFriendshipPort.findExistingFriendship(blockerId, blockedId)).thenReturn(Optional.empty());
        when(saveFriendshipPort.saveFriendship(any(Friendship.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        Friendship result = sut.blockPlayer(command);

        //Assert
        assertEquals(FriendshipStatus.BLOCKED, result.status());
        verify(saveFriendshipPort, times(1)).saveFriendship(any(Friendship.class));
    }

    @Test
    void shouldNotBlockWhenPlayerNotExists() {
        //Arrange
        PlayerId blockerId = PlayerId.generate();
        PlayerId blockedId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(blockerId, blockedId);

        when(loadPlayerPort.existsPlayerWithId(blockerId)).thenReturn(false);

        //Act & Assert
        assertThrows(PlayerNotFoundException.class, () -> sut.blockPlayer(command));
    }

    @Test
    void shouldNotBlockSelf() {
        //Arrange
        PlayerId playerId = PlayerId.generate();
        BlockPlayerCommand command = new BlockPlayerCommand(playerId, playerId);

        when(loadPlayerPort.existsPlayerWithId(playerId)).thenReturn(true);

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.blockPlayer(command));
    }
}