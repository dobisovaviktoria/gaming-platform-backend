package be.kdg.banditgames.chessacl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class GameRegisteredMessage {
    @JsonProperty("registrationId")
    private String registrationId;
    
    @JsonProperty("frontendUrl")
    private String frontendUrl;
    
    @JsonProperty("pictureUrl")
    private String pictureUrl;
    
    @JsonProperty("availableAchievements")
    private List<AvailableAchievement> availableAchievements;

    @Data
    public static class AvailableAchievement {
        @JsonProperty("code")
        private String code;
        
        @JsonProperty("description")
        private String description;
    }
}
