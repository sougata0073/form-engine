package com.sougata.form_engine.exception;

import com.sougata.form_engine.constant.QuestionType;

public class NoQuestionDataManagerFoundException extends RuntimeException {
    public NoQuestionDataManagerFoundException(QuestionType questionType) {
        super("No question data manager found for question type: " + questionType);
    }
}
