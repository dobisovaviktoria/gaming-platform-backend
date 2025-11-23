package be.kdg.banditgames.player.port.in;

public record GetCurrentUserQuery(String keycloakId, String email, String username) {}
