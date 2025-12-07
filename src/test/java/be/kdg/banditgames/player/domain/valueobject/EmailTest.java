package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.exceptions.InvalidEmailFormatException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {
    @Test
    void shouldCreateValidEmail() {
        Email email = new Email("user@example.com");
        assertEquals("user@example.com", email.value());
    }

    @Test
    void shouldThrowExceptionForNullEmail() {
        assertThrows(InvalidEmailFormatException.class, () -> new Email(null));
    }

    @Test
    void shouldThrowExceptionForInvalidEmailFormat() {
        assertThrows(InvalidEmailFormatException.class, () -> new Email("invalid-email"));
    }

    @Test
    void shouldThrowExceptionForEmailWithoutDomain() {
        assertThrows(InvalidEmailFormatException.class, () -> new Email("user@"));
    }
}
