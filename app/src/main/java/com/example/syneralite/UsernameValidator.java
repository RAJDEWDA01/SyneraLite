package com.example.syneralite;

import java.util.regex.Pattern;

public final class UsernameValidator {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]+$");

    public enum ValidationError {
        NONE,
        EMPTY,
        TOO_SHORT,
        TOO_LONG,
        INVALID_CHARACTERS
    }

    private UsernameValidator() {
        // Utility class.
    }

    public static ValidationError validate(String rawUsername) {
        if (rawUsername == null) {
            return ValidationError.EMPTY;
        }

        String username = rawUsername.trim();
        if (username.isEmpty()) {
            return ValidationError.EMPTY;
        }

        if (username.length() < AppConstants.USERNAME_MIN_LENGTH) {
            return ValidationError.TOO_SHORT;
        }

        if (username.length() > AppConstants.USERNAME_MAX_LENGTH) {
            return ValidationError.TOO_LONG;
        }

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return ValidationError.INVALID_CHARACTERS;
        }

        return ValidationError.NONE;
    }
}
