package com.sougata.form_engine.exception;

import com.sougata.form_engine.constant.QuestionType;

public class NoQuestionDataRepositoryFoundException extends RuntimeException {
    public NoQuestionDataRepositoryFoundException(QuestionType questionType) {
        super("No question data repository found for question type: " + questionType.name());
    }
}
