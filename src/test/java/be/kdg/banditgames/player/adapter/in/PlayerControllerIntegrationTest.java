package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.player.adapter.out.friendship.FriendshipJpaEntity;
import be.kdg.banditgames.player.adapter.out.friendship.FriendshipJpaRepository;
import be.kdg.banditgames.player.adapter.out.player.PlayerJpaEntity;
import be.kdg.banditgames.player.adapter.out.player.PlayerJpaRepository;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class PlayerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlayerJpaRepository playerJpaRepository;

    @Autowired
    private FriendshipJpaRepository friendshipRepository;

    private String testPlayerId;
    private String testPlayerEmail;
    private String testPlayerUsername;
    private UUID otherPlayerId;

    @BeforeEach
    void setUp() {
        testPlayerId = UUID.randomUUID().toString();
        testPlayerEmail = "player1@example.com";
        testPlayerUsername = "player1";
        otherPlayerId = UUID.randomUUID();

        PlayerJpaEntity player1 = new PlayerJpaEntity();
        player1.setId(UUID.fromString(testPlayerId));
        player1.setAuthId(testPlayerId);
        player1.setEmail(testPlayerEmail);
        player1.setUsername(testPlayerUsername);
        player1.setCreatedAt(LocalDateTime.now());
        playerJpaRepository.save(player1);

        PlayerJpaEntity player2 = new PlayerJpaEntity();
        player2.setId(otherPlayerId);
        player2.setAuthId(otherPlayerId.toString());
        player2.setEmail("player2@example.com");
        player2.setUsername("player2");
        player2.setCreatedAt(LocalDateTime.now());
        playerJpaRepository.save(player2);
    }

    @AfterEach
    void tearDown() {
        friendshipRepository.deleteAll();
        playerJpaRepository.deleteAll();
    }

    @Test
    void shouldGetCurrentPlayer() throws Exception {
        //Arrange
        final var request = get("/api/players/current")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value(testPlayerEmail))
                .andExpect(jsonPath("$.username").value(testPlayerUsername));
    }

    @Test
    void shouldNotGetCurrentPlayerWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = get("/api/players/current");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetAllPlayers() throws Exception {
        //Arrange
        final var request = get("/api/players")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void shouldGetPlayerProfile() throws Exception {
        //Arrange
        final var request = get("/api/players/" + otherPlayerId)
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value("player2"));
    }

    @Test
    void shouldGetFriendsList() throws Exception {
        //Arrange
        FriendshipJpaEntity friendship = new FriendshipJpaEntity();
        friendship.setId(UUID.randomUUID());
        friendship.setRequesterId(UUID.fromString(testPlayerId));
        friendship.setRecipientId(otherPlayerId);
        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setCreatedAt(LocalDateTime.now());
        friendshipRepository.save(friendship);

        final var request = get("/api/players/friends")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldSendFriendRequest() throws Exception {
        //Arrange
        final var request = post("/api/players/" + otherPlayerId + "/friends")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldGetPendingRequests() throws Exception {
        //Arrange
        FriendshipJpaEntity friendship = new FriendshipJpaEntity();
        friendship.setId(UUID.randomUUID());
        friendship.setRequesterId(otherPlayerId);
        friendship.setRecipientId(UUID.fromString(testPlayerId));
        friendship.setStatus(FriendshipStatus.PENDING);
        friendship.setCreatedAt(LocalDateTime.now());
        friendshipRepository.save(friendship);

        final var request = get("/api/players/requests")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldAcceptFriendRequest() throws Exception {
        //Arrange
        FriendshipJpaEntity friendship = new FriendshipJpaEntity();
        UUID friendshipId = UUID.randomUUID();
        friendship.setId(friendshipId);
        friendship.setRequesterId(otherPlayerId);
        friendship.setRecipientId(UUID.fromString(testPlayerId));
        friendship.setStatus(FriendshipStatus.PENDING);
        friendship.setCreatedAt(LocalDateTime.now());
        friendshipRepository.save(friendship);

        final var request = post("/api/players/friends/" + friendshipId + "/accept")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    void shouldRejectFriendRequest() throws Exception {
        //Arrange
        FriendshipJpaEntity friendship = new FriendshipJpaEntity();
        UUID friendshipId = UUID.randomUUID();
        friendship.setId(friendshipId);
        friendship.setRequesterId(otherPlayerId);
        friendship.setRecipientId(UUID.fromString(testPlayerId));
        friendship.setStatus(FriendshipStatus.PENDING);
        friendship.setCreatedAt(LocalDateTime.now());
        friendshipRepository.save(friendship);

        final var request = post("/api/players/friends/" + friendshipId + "/reject")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void shouldBlockPlayer() throws Exception {
        //Arrange
        final var request = post("/api/players/" + otherPlayerId + "/block")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void shouldAddFavoriteGame() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();

        final var request = post("/api/players/favorites/" + gameId)
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void shouldRemoveFavoriteGame() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();

        final var request = delete("/api/players/favorites/" + gameId)
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", testPlayerEmail);
                    jwt.claim("preferred_username", testPlayerUsername);
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void shouldNotSendFriendRequestWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = post("/api/players/" + otherPlayerId + "/friends");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }
}