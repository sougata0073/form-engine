package com.sougata.form_engine.exception;

import java.util.UUID;

public class FormAccessorNotFoundException extends RuntimeException {
    public FormAccessorNotFoundException(UUID formId, String accessorEmail) {
        super("Form accessor not found for form ID: " + formId + " accessor Email ID: " + accessorEmail);
    }
}
