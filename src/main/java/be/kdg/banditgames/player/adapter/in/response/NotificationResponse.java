package be.kdg.banditgames.player.adapter.in.response;

import java.time.LocalDateTime;

public record NotificationResponse(
        String relatedId,
        String content,
        NotificationType type,
        LocalDateTime stamp
) {
}
