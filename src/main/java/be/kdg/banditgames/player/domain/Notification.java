package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.adapter.in.response.NotificationType;

import java.time.LocalDateTime;

public class Notification {
    private final String relatedId;
    private final String content;
    private final NotificationType type;
    private final LocalDateTime stamp;

    public Notification(String relatedId, String content, NotificationType type, LocalDateTime stamp) {
        this.relatedId = relatedId;
        this.content = content;
        this.type = type;
        this.stamp = stamp;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public String getContent() {
        return content;
    }

    public NotificationType getType() {
        return type;
    }

    public LocalDateTime getStamp() {
        return stamp;
    }
}
