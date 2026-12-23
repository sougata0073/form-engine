package com.sougata.form_engine.exception;

import com.sougata.form_engine.constant.QuestionType;

public class NoQuestionManagerFoundException extends RuntimeException {
    public NoQuestionManagerFoundException(QuestionType questionType) {
        super(String.format("Question manager not found for Question Type: %s", questionType.name()));
    }
}
