package com.sougata.form_engine.exception;

import com.sougata.form_engine.constant.QuestionType;

public class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(QuestionType questionType, Long questionId) {
        super(String.format("Question not found for Question Type: %s and Question ID: %d", questionType.getDisplayName(), questionId));
    }

    public QuestionNotFoundException(Long questionId) {
        super("Question not found with ID: " + questionId);
    }

}
