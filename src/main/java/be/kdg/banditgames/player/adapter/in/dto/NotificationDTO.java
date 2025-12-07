package be.kdg.banditgames.player.adapter.in.dto;

import java.time.LocalDateTime;

public record NotificationDTO(
        String relatedId,
        String content,
        NotificationType type,
        LocalDateTime stamp
) {
}
