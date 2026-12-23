package com.sougata.form_engine.exception;

public class InvalidFormResponseIdentifierException extends RuntimeException {
    public InvalidFormResponseIdentifierException(String formResponsesIdentifier) {
        super("Invalid Form Responses Identifier. Identifier: " + formResponsesIdentifier);
    }
}
