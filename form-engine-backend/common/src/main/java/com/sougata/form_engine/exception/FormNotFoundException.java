package com.sougata.form_engine.exception;

import java.util.UUID;

public class FormNotFoundException extends RuntimeException {
    public FormNotFoundException(UUID formId) {
        super("Form not found with ID: " + formId);
    }
}
