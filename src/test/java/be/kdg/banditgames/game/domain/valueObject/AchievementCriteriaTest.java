package be.kdg.banditgames.game.domain.valueObject;

import be.kdg.banditgames.game.domain.valueobject.AchievementCriteria;
import be.kdg.banditgames.game.domain.valueobject.CriteriaType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AchievementCriteriaTest {

    @Test
    void shouldCreateCriteriaFromValidJson() {
        //Arrange
        String json = "{\"type\":\"WINS_COUNT\",\"threshold\":10}";

        //Act
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);

        //Assert
        assertNotNull(criteria);
        assertEquals(CriteriaType.WINS_COUNT, criteria.type());
        assertEquals(10, criteria.threshold());
    }

    @Test
    void shouldConvertCriteriaToJson() {
        //Arrange
        String json = "{\"type\":\"GAMES_PLAYED\",\"threshold\":50}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);

        //Act
        String result = criteria.toJson();

        //Assert
        assertNotNull(result);
        assertTrue(result.contains("GAMES_PLAYED"));
        assertTrue(result.contains("50"));
    }

    @Test
    void shouldThrowExceptionForInvalidJson() {
        //Arrange
        String invalidJson = "not-valid-json";

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                AchievementCriteria.fromJson(invalidJson)
        );
    }

    @Test
    void shouldThrowExceptionForMissingTypeField() {
        //Arrange
        String jsonWithoutType = "{\"threshold\":10}";

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                AchievementCriteria.fromJson(jsonWithoutType)
        );
    }

    @Test
    void shouldHandleDefaultThresholdWhenMissing() {
        //Arrange
        String jsonWithoutThreshold = "{\"type\":\"PERFECT_GAME\"}";

        //Act
        AchievementCriteria criteria = AchievementCriteria.fromJson(jsonWithoutThreshold);

        //Assert
        assertEquals(0, criteria.threshold());
    }
}