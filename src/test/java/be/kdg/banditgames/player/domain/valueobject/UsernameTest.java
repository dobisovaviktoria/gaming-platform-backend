package be.kdg.banditgames.player.domain.valueobject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsernameTest {

    @Test
    void constructorShouldAcceptValidUsername() {
        // Act
        Username username = new Username("validuser");

        // Assert
        assertThat(username.value()).isEqualTo("validuser");
    }

    @Test
    void constructorShouldRejectShortUsername() {
        // Act & Assert
        assertThatThrownBy(() -> new Username("ab"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username must be at least 3 characters");
    }

    @Test
    void constructorShouldRejectBlankUsername() {
        // Act & Assert
        assertThatThrownBy(() -> new Username("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructorShouldRejectNullUsername() {
        // Act & Assert
        assertThatThrownBy(() -> new Username(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
