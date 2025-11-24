package be.kdg.banditgames.game.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "achievements")
public class AchievementEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String gameId;
    @Column(nullable = false)
    private String name;
    private String description;
    private String criteria;

    public AchievementEntity(UUID id, String gameId, String name, String description, String criteria) {
        this.id = id;
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.criteria = criteria;
    }

    public AchievementEntity() {

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCriteria() {
        return criteria;
    }

    public void setCriteria(String criteria) {
        this.criteria = criteria;
    }
}
