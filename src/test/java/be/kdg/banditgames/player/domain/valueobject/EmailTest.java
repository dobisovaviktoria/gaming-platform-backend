package be.kdg.banditgames.player.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void constructorShouldAcceptValidEmail() {
        // Act
        Email email = new Email("test@example.com");

        // Assert
        assertThat(email.value()).isEqualTo("test@example.com");
    }

    @Test
    void constructorShouldRejectInvalidEmail() {
        // Act & Assert
        assertThatThrownBy(() -> new Email("invalid-email"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email format");
    }

    @Test
    void constructorShouldRejectNullEmail() {
        // Act & Assert
        assertThatThrownBy(() -> new Email(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
