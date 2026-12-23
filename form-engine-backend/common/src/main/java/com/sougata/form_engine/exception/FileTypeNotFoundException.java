package com.sougata.form_engine.exception;

public class FileTypeNotFoundException extends RuntimeException {
    public FileTypeNotFoundException(String fileCategory) {
        super(String.format("File type not found for category: %s", fileCategory));
    }
}
