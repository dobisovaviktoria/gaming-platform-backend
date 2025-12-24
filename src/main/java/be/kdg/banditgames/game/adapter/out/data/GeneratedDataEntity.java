package be.kdg.banditgames.game.adapter.out.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "generated_data")
public class GeneratedDataEntity {

    @Id
    private UUID id;
    @Column(nullable = false)
    private int wins;
    @Column(nullable = false)
    private int draws;
    @Column(nullable = false)
    private int losses;
    @Column(nullable = false)
    private String game;
    @Column(nullable = false)
    private String path;
    @Column(nullable = false)
    private String player1;
    @Column(nullable = false)
    private String player2;

    public GeneratedDataEntity(UUID id, int wins, int draws, int losses, String game, String path, String player1, String player2) {
        this.id = id;
        this.wins = wins;
        this.draws = draws;
        this.losses = losses;
        this.game = game;
        this.path = path;
        this.player1 = player1;
        this.player2 = player2;
    }

    public GeneratedDataEntity() {

    }

    public UUID getId() {
        return id;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public int getLosses() {
        return losses;
    }

    public String getGame() {
        return game;
    }

    public String getPath() {
        return path;
    }

    public String getPlayer1() {
        return player1;
    }

    public String getPlayer2() {
        return player2;
    }
}
