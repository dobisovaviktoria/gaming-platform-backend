package be.kdg.banditgames.player.adapter.out;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "players")
public class PlayerEntity {
    @Id
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String authId; // Keycloak ID
    
    @Column(nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @ElementCollection
    @CollectionTable(name = "player_favorite_games", joinColumns = @JoinColumn(name = "player_id"))
    @Column(name = "game_id")
    private List<UUID> favoriteGameIds = new ArrayList<>();
    
    protected PlayerEntity() {}
    
    // Getters and setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getAuthId() { return authId; }
    public void setAuthId(String authId) { this.authId = authId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<UUID> getFavoriteGameIds() { return favoriteGameIds; }
    public void setFavoriteGameIds(List<UUID> favoriteGameIds) { this.favoriteGameIds = favoriteGameIds; }
}
