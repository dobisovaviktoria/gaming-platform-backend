package be.kdg.banditgames.player.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerIdTest {

    @Test
    void generateShouldCreateNewPlayerId() {
        // Act
        PlayerId id1 = PlayerId.generate();
        PlayerId id2 = PlayerId.generate();

        // Assert
        assertThat(id1.value()).isNotNull();
        assertThat(id1.value()).isNotEqualTo(id2.value());
    }

    @Test
    void fromStringShouldCreatePlayerIdFromString() {
        // Arrange
        String uuidString = UUID.randomUUID().toString();

        // Act
        PlayerId playerId = PlayerId.fromString(uuidString);

        // Assert
        assertThat(playerId.value().toString()).isEqualTo(uuidString);
    }

    @Test
    void toStringShouldReturnStringRepresentation() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(uuid);

        // Act
        String result = playerId.toString();

        // Assert
        assertThat(result).isEqualTo(uuid.toString());
    }
}
