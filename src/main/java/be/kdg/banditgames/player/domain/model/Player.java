package be.kdg.banditgames.player.domain.model;

import be.kdg.banditgames.player.domain.valueobject.Username;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Player {
    private final PlayerId id;
    private final Username username;
    private final Email email;
    private final LocalDateTime createdAt;
    private final List<GameId> favoriteGames;
    
    // Private constructor for domain internal use
    private Player(PlayerId id, Username username, Email email, LocalDateTime createdAt, List<GameId> favoriteGames) {
        this.id = Objects.requireNonNull(id, "Player ID cannot be null");
        this.username = Objects.requireNonNull(username, "Username cannot be null");
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.favoriteGames = favoriteGames != null ? new ArrayList<>(favoriteGames) : new ArrayList<>();
    }
    
    // Factory method
    public static Player createNew(Username username, Email email) {
        return new Player(
            PlayerId.generate(),
            username,
            email,
            LocalDateTime.now(),
            new ArrayList<>()
        );
    }

    public static Player fetchedPlayer(PlayerId id, Username username, Email email,  LocalDateTime createdAt,  List<GameId> favoriteGames) {
        return new Player(id,  username, email, createdAt, favoriteGames);
    }
    
    // Domain methods
    public boolean isGameFavorited(GameId gameId) {
        return favoriteGames.contains(gameId);
    }
    
    public List<GameId> getFavoriteGames() {
        return Collections.unmodifiableList(favoriteGames);
    }
    
    // Getters
    public PlayerId getId() { return id; }
    public Username getUsername() { return username; }
    public Email getEmail() { return email; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
