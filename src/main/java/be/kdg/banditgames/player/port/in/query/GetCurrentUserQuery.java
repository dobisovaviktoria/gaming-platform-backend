package be.kdg.banditgames.player.port.in.query;

public record GetCurrentUserQuery(String keycloakId, String email, String username) {}
