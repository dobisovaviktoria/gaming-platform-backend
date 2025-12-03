package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.valueobject.AchievementCriteria;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;

import java.util.Objects;
import java.util.UUID;

public class Achievement {
    private final UUID id;
    private final GameId gameId;
    private final String name;
    private final String description;
    private final AchievementCriteria criteria;

    private Achievement(
            UUID id,
            GameId gameId,
            String name,
            String description,
            AchievementCriteria criteria
    ) {
        this.id = id != null ? id : UUID.randomUUID();
        this.gameId = Objects.requireNonNull(gameId, "Game id cannot be null");
        this.name = Objects.requireNonNull(name, "Achievement name cannot be null");
        this.description = description;
        this.criteria = Objects.requireNonNull(criteria, "Achievement criteria cannot be null");
    }

    public static Achievement create(
            UUID id,
            GameId gameId,
            String name,
            String description,
            String criteriaJson
    ) {
        AchievementCriteria criteria = AchievementCriteria.fromJson(criteriaJson);
        return new Achievement(id, gameId, name, description, criteria);
    }

    public boolean meetsCriteria(PlayerGameStats stats) {
        return criteria.isMet(stats);
    }

    public UUID id() {
        return id;
    }

    public GameId gameId() {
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
