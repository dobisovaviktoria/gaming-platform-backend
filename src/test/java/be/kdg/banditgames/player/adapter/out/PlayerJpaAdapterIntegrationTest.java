package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.Friendship;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlayerJpaAdapterIntegrationTest {

    @Autowired
    private PlayerJpaAdapter playerJpaAdapter;

    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        player1 = Player.createNew(
                new Username("Dilly"),
                new Email("dilly@gmail.com")
        );

        player2 = Player.createNew(
                new Username("Olla"),
                new Email("olla@gail.com")
        );

        playerJpaAdapter.savePlayer(player1, "auth1");
        playerJpaAdapter.savePlayer(player2, "auth2");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                player1.getId(),
                player2.getId(),
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );
        playerJpaAdapter.saveFriendship(friendship);
    }

    @Test
    void testLoadByAuthId() {
        // Act
        Optional<Player> found = playerJpaAdapter.loadByAuthId("auth1");

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getUsername().value()).isEqualTo("Dilly");
    }

    @Test
    void testFindAllPlayers() {
        // Act
        List<Player> allPlayers = playerJpaAdapter.findAllPlayers();

        // Assert
        assertThat(allPlayers).hasSize(2);
    }

    @Test
    void testFindFriendshipById() {
        // Act
        Friendship friendship = playerJpaAdapter.findFriendshipsInvolvingPlayer(player1.getId()).getFirst();
        Optional<Friendship> found = playerJpaAdapter.findFriendshipById(friendship.getId());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(FriendshipStatus.PENDING);
    }

    @Test
    void testFindAcceptedAndPendingFriendships() {
        // Arrange
        List<Friendship> pending = playerJpaAdapter.findPendingFriendRequestsForPlayer(player2.getId());

        Friendship friendship = pending.getFirst();

        // Act
        friendship.accept();
        playerJpaAdapter.saveFriendship(friendship);

        List<Friendship> accepted = playerJpaAdapter.findAcceptedFriendshipsForPlayer(player2.getId());

        // Assert
        assertThat(accepted).hasSize(1);
        assertThat(accepted.getFirst().getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
    }
}
