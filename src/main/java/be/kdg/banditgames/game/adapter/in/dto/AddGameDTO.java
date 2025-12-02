package be.kdg.banditgames.game.adapter.in.dto;

public record AddGameDTO(
        String url,
        String name,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
) {
}
