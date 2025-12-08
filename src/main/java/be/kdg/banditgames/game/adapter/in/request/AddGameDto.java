package be.kdg.banditgames.game.adapter.in.request;

public record AddGameDto(
        String url,
        String name,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
) {
}
