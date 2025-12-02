package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.valueObject.GameId;
import be.kdg.banditgames.game.domain.valueObject.OwnerId;

public class Game {
    private final GameId id;
    private final OwnerId owner;
    private final String name;
    private final String url;
    private final String pictureUrl;
    private final String description;
    private final String rules;
    private final int maxPlayers;
    
    public Game(GameId id, OwnerId owner, String name, String url, String pictureUrl, String description, String rules, int maxPlayers) {
        this.id = id;
        this.owner = owner;
        this.name = name;
        this.url = url;
        this.pictureUrl = pictureUrl;
        this.description = description;
        this.rules = rules;
        this.maxPlayers = maxPlayers;
    }

    public static Game createGame(OwnerId owner, String name, String url, String pictureUrl, String description, String rules, int maxPlayers){
        return new Game(GameId.generate(), owner, name, url, pictureUrl, description, rules, maxPlayers);
    }
    
    // Getters

    public GameId getId() {
        return id;
    }

    public OwnerId getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getRules() {
        return rules;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }
}
