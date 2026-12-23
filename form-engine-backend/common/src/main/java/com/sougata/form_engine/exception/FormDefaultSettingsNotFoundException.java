package com.sougata.form_engine.exception;

import java.util.UUID;

public class FormDefaultSettingsNotFoundException extends RuntimeException {
    public FormDefaultSettingsNotFoundException(UUID userId) {
        super("Form default settings not found for user ID: " + userId);
    }
}
