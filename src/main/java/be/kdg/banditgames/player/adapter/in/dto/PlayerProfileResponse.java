package be.kdg.banditgames.player.adapter.in.dto;

import java.util.List;

public record PlayerProfileResponse(String playerId, String username, String email, List<String> favoriteGameIds) {}
