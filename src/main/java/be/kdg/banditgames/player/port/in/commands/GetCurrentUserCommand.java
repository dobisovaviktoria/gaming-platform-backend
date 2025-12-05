package be.kdg.banditgames.player.port.in.commands;

public record GetCurrentUserCommand(String keycloakId, String email, String username) {}
