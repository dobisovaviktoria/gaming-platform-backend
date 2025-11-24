package be.kdg.banditgames.game.domain;

import java.util.UUID;

public class Achievement {
    private UUID achievementId;
    private String gameId;
    private String name;
    private String description;
    private String criteria;

    private Achievement(UUID id, String gameId, String name, String description, String criteria) {
        if (id == null) {
            this.achievementId = UUID.randomUUID();
        } else {
            this.achievementId = id;
        }
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.criteria = criteria;
    }

    public static Achievement create(UUID id, String gameId, String name, String description, String criteria){
        return new Achievement(id, gameId, name, description, criteria);
    }

    public UUID id() {
        return achievementId;
    }

    public String gameId() {
        return gameId;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public String criteria() {
        return criteria;
    }
}
