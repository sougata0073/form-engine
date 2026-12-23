package com.sougata.form_engine.exception;

public class JsonParsingException extends RuntimeException {
    public JsonParsingException(String json) {
        super("Error parsing JSON: " + json);
    }
}
