package be.kdg.banditgames.chessacl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class GameRegisteredMessage {
    private String registrationId;
    private String frontendUrl;
    private String pictureUrl;
    private List<AvailableAchievement> availableAchievements;

    @Data
    public static class AvailableAchievement {
        private String code;
        private String description;
    }
}
