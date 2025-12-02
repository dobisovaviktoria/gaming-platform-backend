package be.kdg.banditgames.game.domain.valueObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AchievementCriteria {
    private static final ObjectMapper mapper = new ObjectMapper();

    private final CriteriaType type;
    private final int threshold;
    private final JsonNode additionalData;

    private AchievementCriteria(CriteriaType type, int threshold, JsonNode additionalData) {
        this.type = type;
        this.threshold = threshold;
        this.additionalData = additionalData;
    }

    public static AchievementCriteria fromJson(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            JsonNode typeNode = node.get("type");
            if (typeNode == null) {
                throw new IllegalArgumentException("Missing 'type' field in criteria JSON: " + json);
            }
            CriteriaType type = CriteriaType.valueOf(typeNode.asText());
            int threshold = node.has("threshold") ? node.get("threshold").asInt() : 0;
            return new AchievementCriteria(type, threshold, node);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid criteria JSON: " + json, e);
        }
    }

    public boolean isMet(PlayerGameStats stats) {
        return switch (type) {
            case WINS_COUNT -> stats.wins() >= threshold;
            case GAMES_PLAYED -> stats.gamesPlayed() >= threshold;
            case SCORE_THRESHOLD -> stats.totalScore() >= threshold;
            case KILLS_COUNT -> stats.totalKills() >= threshold;
            case WIN_STREAK -> stats.currentWinStreak() >= threshold;
            case PERFECT_GAME -> stats.perfectGames() > 0;
        };
    }

    public String toJson() {
        try {
            return mapper.writeValueAsString(additionalData != null ? additionalData :
                    mapper.createObjectNode()
                            .put("type", type.name())
                            .put("threshold", threshold));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize criteria", e);
        }
    }

    public CriteriaType getType() {
        return type;
    }

    public int getThreshold() {
        return threshold;
    }

    public enum CriteriaType {
        WINS_COUNT,
        GAMES_PLAYED,
        SCORE_THRESHOLD,
        KILLS_COUNT,
        WIN_STREAK,
        PERFECT_GAME
    }
}
