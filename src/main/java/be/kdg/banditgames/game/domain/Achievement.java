package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.valueObject.AchievementCriteria;
import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;

import java.util.UUID;

public class Achievement {
    private final UUID achievementId;
    private final String gameId;
    private final String name;
    private final String description;
    private final AchievementCriteria criteria;

    private Achievement(UUID id, String gameId, String name, String description, AchievementCriteria criteria) {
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

    public static Achievement create(UUID id, String gameId, String name, String description, String criteriaJson) {
        AchievementCriteria criteria = AchievementCriteria.fromJson(criteriaJson);
        return new Achievement(id, gameId, name, description, criteria);
    }

    public boolean meetsCriteria(PlayerGameStats stats) {
        return criteria.isMet(stats);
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
        return criteria.toJson();
    }

    public AchievementCriteria getCriteriaObject() {
        return criteria;
    }
}
