package com.example.syneralite;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class UsernameValidatorTest {

    @Test
    public void validate_returnsEmpty_forNullAndBlankUsernames() {
        assertEquals(UsernameValidator.ValidationError.EMPTY, UsernameValidator.validate(null));
        assertEquals(UsernameValidator.ValidationError.EMPTY, UsernameValidator.validate("   "));
    }

    @Test
    public void validate_rejectsInvalidLengths() {
        assertEquals(UsernameValidator.ValidationError.TOO_SHORT, UsernameValidator.validate("ab"));
        assertEquals(UsernameValidator.ValidationError.TOO_LONG, UsernameValidator.validate("abcdefghijklmnopqrstuvwxy"));
    }

    @Test
    public void validate_rejectsInvalidCharacters() {
        assertEquals(UsernameValidator.ValidationError.INVALID_CHARACTERS, UsernameValidator.validate("alice!"));
        assertEquals(UsernameValidator.ValidationError.INVALID_CHARACTERS, UsernameValidator.validate("alice bob"));
    }

    @Test
    public void validate_acceptsExpectedUsernameFormat() {
        assertEquals(UsernameValidator.ValidationError.NONE, UsernameValidator.validate("alice_123"));
    }
}
