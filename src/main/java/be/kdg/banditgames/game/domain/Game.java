package be.kdg.banditgames.game.domain;

public class Game {
    private final GameId id;
    private final int maxPlayers;
    private final String description;
    private final boolean isAvailable;
    
    public Game(GameId id, int maxPlayers, String description, boolean isAvailable) {
        this.id = id;
        this.maxPlayers = maxPlayers;
        this.description = description;
        this.isAvailable = isAvailable;
    }
    
    // Getters
    public GameId getId() { return id; }
    public int getMaxPlayers() { return maxPlayers; }
    public String getDescription() { return description; }
    public boolean isAvailable() { return isAvailable; }
}
