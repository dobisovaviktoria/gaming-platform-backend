package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.exceptions.InvalidPlayerNumberException;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;

import java.util.Objects;

public class Game {
    private final GameId id;
    private final OwnerId owner;
    private final String name;
    private final String url;
    private final String pictureUrl;
    private final String description;
    private final String rules;
    private final int maxPlayers;
    private boolean approved;
    
    private Game(GameId id, OwnerId owner, String name, String url, String pictureUrl, String description, String rules, int maxPlayers,  boolean approved) {
        this.id = Objects.requireNonNull(id, "ID cannot be null");
        this.owner = Objects.requireNonNull(owner, "Game has to have an owner");
        this.name = Objects.requireNonNull(name, "Game needs to have a name");
        this.url = Objects.requireNonNull(url, "Game needs to have a url");
        this.pictureUrl = pictureUrl;
        this.description = description;
        this.rules = rules;
        this.maxPlayers = validateMaxPlayers(maxPlayers);
        this.approved = approved;
    }

    public static Game create(OwnerId owner, String name, String url, String pictureUrl, String description, String rules, int maxPlayers){
        return new Game(GameId.generate(), owner, name, url, pictureUrl, description, rules, maxPlayers, false);
    }

    public static Game retrieve(GameId id, OwnerId owner, String name, String url, String pictureUrl, String description, String rules, int maxPlayers, boolean approved){
        return new Game(id, owner, name, url, pictureUrl, description, rules, maxPlayers, approved);
    }

    public void approveGame() {
        this.approved = true;
    }

    private int validateMaxPlayers(int maxPlayers) {
        if (maxPlayers < 1) {
            throw new InvalidPlayerNumberException("Number of players must be greater than 0");
        }
        return maxPlayers;
    }

    public GameId id() {
        return id;
    }

    public OwnerId owner() {
        return owner;
    }

    public String name() {
        return name;
    }

    public String url() {
        return url;
    }

    public String pictureUrl() {
        return pictureUrl;
    }

    public String description() {
        return description;
    }

    public String rules() {
        return rules;
    }

    public int maxPlayers() {
        return maxPlayers;
    }

    public boolean approved() {
        return approved;
    }
}
