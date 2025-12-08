package be.kdg.banditgames.game.adapter.in.response;

public record GameResponseDto(
        String id,
        String name,
        String url,
        String pictureUrl,
        String description,
        String rules,
        int maxPlayers
) {}
