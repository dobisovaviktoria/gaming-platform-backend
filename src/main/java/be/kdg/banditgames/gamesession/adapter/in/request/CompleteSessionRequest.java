package be.kdg.banditgames.gamesession.adapter.in.request;

import java.util.UUID;

public record CompleteSessionRequest(
        UUID winnerId
) {}
