package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.adapter.out.player.PlayerJpaAdapter;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Player;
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
        player1 = Player.create(
                new Username("Dilly"),
                new Email("dilly@gmail.com")
        );

        player2 = Player.create(
                new Username("Olla"),
                new Email("olla@gail.com")
        );

        playerJpaAdapter.savePlayer(player1, "auth1");
        playerJpaAdapter.savePlayer(player2, "auth2");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                player1.id(),
                player2.id(),
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                null
        );
        playerJpaAdapter.saveFriendship(friendship);
    }

    @Test
    void testFindByAuthId() {
        // Act
        Optional<Player> found = playerJpaAdapter.findByAuthId("auth1");

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().username().value()).isEqualTo("Dilly");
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
        Friendship friendship = playerJpaAdapter.loadFriendshipsInvolvingPlayer(player1.id()).getFirst();
        Optional<Friendship> found = playerJpaAdapter.loadFriendshipById(friendship.id());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().status()).isEqualTo(FriendshipStatus.PENDING);
    }

    @Test
    void testFindAcceptedAndPendingFriendships() {
        // Arrange
        List<Friendship> pending = playerJpaAdapter.loadPendingFriendRequestsForPlayer(player2.id());

        Friendship friendship = pending.getFirst();

        // Act
        friendship.accept();
        playerJpaAdapter.saveFriendship(friendship);

        List<Friendship> accepted = playerJpaAdapter.loadAcceptedFriendshipsForPlayer(player2.id());

        // Assert
        assertThat(accepted).hasSize(1);
        assertThat(accepted.getFirst().status()).isEqualTo(FriendshipStatus.ACCEPTED);
    }
}
