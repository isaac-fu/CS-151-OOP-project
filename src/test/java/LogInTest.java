import org.junit.jupiter.api.Test;

import test.LogInValidator;

import static org.junit.jupiter.api.Assertions.*;

public class LogInTest {
    @Test
    void usernameTooShort() {
        assertFalse(LogInValidator.isValidUsername("ab"));
        assertFalse(LogInValidator.isValidUsername("abc"));

    }

    @Test
    void passwordTooShort() {
        assertFalse(LogInValidator.isValidPassword("ab"));
        assertFalse(LogInValidator.isValidPassword("abc"));

    }

    @Test
    void goodUsername(){
        assertTrue(LogInValidator.isValidPassword("Some1"));
        assertTrue(LogInValidator.isValidPassword("Some2"));
    }

    @Test
    void goodPassword(){
        assertTrue(LogInValidator.isValidPassword("Some1"));
        assertTrue(LogInValidator.isValidPassword("Some2"));
    }
    
    @Test
    void goodLogIn(){
        assertTrue(LogInValidator.isValidUsername("Some1"));
        assertTrue(LogInValidator.isValidPassword("Some2"));
    }
    
    @Test
    void badLogIn(){
        assertFalse(LogInValidator.isValidUsername("ab"));
        assertFalse(LogInValidator.isValidPassword("abc"));
    }
}

