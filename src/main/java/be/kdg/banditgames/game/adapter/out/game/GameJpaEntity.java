package be.kdg.banditgames.game.adapter.out.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "games")
public class GameJpaEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID owner;
    
    @Column(nullable = false, length = 255)
    private String game_name;

    @Column(nullable = false, length = 255)
    private String url;

    @Column(nullable = false, length = 255)
    private String picture_url;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, length = 255)
    private String rules;

    @Column(nullable = false)
    private int max_players;

    @Column(nullable = false)
    private boolean approved;
    
    public GameJpaEntity() {}

    public GameJpaEntity(UUID id, UUID owner, String game_name, String url, String picture_url, String description, String rules, int max_players, boolean approved) {
        this.id = id;
        this.owner = owner;
        this.game_name = game_name;
        this.url = url;
        this.picture_url = picture_url;
        this.description = description;
        this.rules = rules;
        this.max_players = max_players;
        this.approved = approved;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public String getGame_name() {
        return game_name;
    }

    public void setGame_name(String name) {
        this.game_name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPicture_url() {
        return picture_url;
    }

    public void setPicture_url(String pictureUrl) {
        this.picture_url = pictureUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRules() {
        return rules;
    }

    public void setRules(String rules) {
        this.rules = rules;
    }

    public int getMax_players() {
        return max_players;
    }

    public void setMax_players(int maxPlayers) {
        this.max_players = maxPlayers;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
