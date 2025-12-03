package be.kdg.banditgames.player.domain;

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

    private Player(PlayerId id, Username username, Email email, LocalDateTime createdAt, List<GameId> favoriteGames) {
        this.id = Objects.requireNonNull(id, "Player ID cannot be null");
        this.username = Objects.requireNonNull(username, "Username cannot be null");
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at timestamp cannot be null");
        this.favoriteGames = favoriteGames != null ? new ArrayList<>(favoriteGames) : new ArrayList<>();
    }

    public static Player create(Username username, Email email) {
        return new Player(
                PlayerId.generate(),
                username,
                email,
                LocalDateTime.now(),
                new ArrayList<>()
        );
    }

    public static Player retrieve(PlayerId id, Username username, Email email,  LocalDateTime createdAt,  List<GameId> favoriteGames) {
        return new Player(id, username, email, createdAt, favoriteGames);
    }

    public void addFavoriteGame(GameId gameId) {
        Objects.requireNonNull(gameId, "Game ID cannot be null");

        if (!this.favoriteGames.contains(gameId)) {
            this.favoriteGames.add(gameId);
        }
    }

    public void removeFavoriteGame(GameId gameId) {
        Objects.requireNonNull(gameId, "Game ID cannot be null");
        this.favoriteGames.remove(gameId);
    }

    public PlayerId id() { return id; }
    public Username username() { return username; }
    public Email email() { return email; }
    public LocalDateTime createdAt() { return createdAt; }
    public List<GameId> favoriteGames() {return Collections.unmodifiableList(favoriteGames);}
}
