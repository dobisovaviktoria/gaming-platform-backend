package be.kdg.banditgames.game.adapter.in.response;

public record GeneratedDataResponse(
        String id,
        int wins,
        int draws,
        int losses,
        String game,
        String path,
        String player1,
        String player2
) {
}
