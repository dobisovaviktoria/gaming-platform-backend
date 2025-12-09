package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.adapter.in.response.NotificationType;
import be.kdg.banditgames.player.domain.Friendship;
import be.kdg.banditgames.player.domain.Notification;
import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.FriendshipStatus;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.in.NotificationsUseCase;
import be.kdg.banditgames.player.port.out.LoadFriendshipPort;
import be.kdg.banditgames.player.port.out.LoadPlayerAchievementPort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class NotificationsUseCaseImpl implements NotificationsUseCase {

    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final LoadFriendshipPort loadFriendshipPort;


    public NotificationsUseCaseImpl(LoadPlayerAchievementPort loadPlayerAchievementPort, LoadFriendshipPort loadFriendshipPort) {
        this.loadPlayerAchievementPort = loadPlayerAchievementPort;
        this.loadFriendshipPort = loadFriendshipPort;
    }

    @Override
    public List<Notification> getNotifications(PlayerId id) {
        List<PlayerAchievementProgress> achievements = loadPlayerAchievementPort.findByPlayerId(id).stream().filter(PlayerAchievementProgress::isUnlocked).toList();
        List<Friendship> friendships = loadFriendshipPort.findFriendshipsInvolvingPlayer(id);
        List<Notification> notifications = new ArrayList<>();
        notifications.addAll(achievements.stream().map(achievement -> new Notification(achievement.achievementId(), achievement.toString(), NotificationType.APP_ACHIEVEMENT, achievement.unlockedAt())).toList());
        notifications.addAll(friendships.stream().map(friendship -> {
            switch (friendship.status()) {
                case FriendshipStatus.PENDING:
                    if (friendship.recipientId().equals(id)) {
                        return new Notification(friendship.requesterId().toString(), friendship.requesterId().toString() + " wants to be your friend", NotificationType.FRIEND_REQUEST, friendship.createdAt());
                    }
                    break;
                case FriendshipStatus.ACCEPTED:
                    if (friendship.requesterId().equals(id)) {
                        return new Notification(friendship.recipientId().toString(), friendship.requesterId().toString() + " became your friend", NotificationType.FRIEND_ADDED, friendship.updatedAt());
                    } else {
                        return new Notification(friendship.requesterId().toString(), friendship.recipientId().toString() + " became your friend", NotificationType.FRIEND_ADDED, friendship.updatedAt());
                    }

            }
            return null;
        }).toList());
        notifications = notifications.stream().filter(Objects::nonNull).toList();
        return notifications;
    }
}
