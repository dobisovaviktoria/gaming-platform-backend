package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.domain.Notification;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;

public interface NotificationsUseCase {
    public List<Notification> getNotifications(PlayerId id);
}
