package be.kdg.banditgames.gamesession.domain.valueobject;

import java.util.UUID;

public record InvitationId(UUID value) {
    public static InvitationId generate() {
        return new InvitationId(UUID.randomUUID());
    }
    public static InvitationId from(String value) {
        return new InvitationId(UUID.fromString(value));
    }
}
