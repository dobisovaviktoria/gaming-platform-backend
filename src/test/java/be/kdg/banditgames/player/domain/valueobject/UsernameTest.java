package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.exceptions.InvalidUsernameFormatException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsernameTest {
    @Test
    void shouldCreateValidUsername() {
        Username username = new Username("ValidName");
        assertEquals("ValidName", username.value());
    }

    @Test
    void shouldCreateUsernameWithMinimumLength() {
        Username username = new Username("abc");
        assertEquals("abc", username.value());
    }

    @Test
    void shouldThrowExceptionForNullUsername() {
        assertThrows(InvalidUsernameFormatException.class, () -> new Username(null));
    }

    @Test
    void shouldThrowExceptionForBlankUsername() {
        assertThrows(InvalidUsernameFormatException.class, () -> new Username("   "));
    }

    @Test
    void shouldThrowExceptionForTooShortUsername() {
        assertThrows(InvalidUsernameFormatException.class, () -> new Username("ab"));
    }
}

