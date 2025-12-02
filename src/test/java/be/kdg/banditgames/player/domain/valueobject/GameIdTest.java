package be.kdg.banditgames.player.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameIdTest {

    @Test
    void generateShouldCreateNewGameId() {
        // Act
        GameId id1 = GameId.generate();
        GameId id2 = GameId.generate();

        // Assert
        assertThat(id1.value()).isNotNull();
        assertThat(id1.value()).isNotEqualTo(id2.value());
    }

    @Test
    void fromStringShouldCreateGameIdFromString() {
        // Arrange
        String uuidString = UUID.randomUUID().toString();

        // Act
        GameId gameId = GameId.fromString(uuidString);

        // Assert
        assertThat(gameId.value().toString()).isEqualTo(uuidString);
    }
}
