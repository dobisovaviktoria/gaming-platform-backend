package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.valueObject.GeneratedDataId;

import java.util.UUID;

public class GeneratedData {

    private final GeneratedDataId id;
    private final int wins;
    private final int draws;
    private final int losses;
    private final String game;
    private final String path;
    private final String player1;
    private final String player2;

    public GeneratedData(GeneratedDataId id, int wins, int draws, int losses, String game, String path, String player1, String player2) {
        this.id = id;
        this.wins = wins;
        this.draws = draws;
        this.losses = losses;
        this.game = game;
        this.path = path;
        this.player1 = player1;
        this.player2 = player2;
    }

    public static GeneratedData create(int wins, int draws, int losses, String game, String path,  String player1, String player2) {
        return new GeneratedData(new GeneratedDataId(UUID.randomUUID()), wins, draws, losses, game, path, player1, player2);
    }

    public GeneratedDataId getId() {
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
