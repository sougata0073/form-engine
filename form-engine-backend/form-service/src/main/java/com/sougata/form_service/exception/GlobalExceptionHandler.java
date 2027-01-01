package com.sougata.form_service.exception;

import com.sougata.form_engine.constant.ProblemDetailProperty;
import com.sougata.form_engine.constant.ProblemDetailTitle;
import com.sougata.form_engine.exception.*;
import com.sougata.form_engine.util.JsonUtil;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(FormNotAcceptingResponseException.class)
    public ProblemDetail handleFormNotAcceptingResponseException(FormNotAcceptingResponseException ex) {

        log.error("FormNotAcceptingResponseException occurred: {}", ex.getDto().getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getDto().getMessage()
        );

        pb.setTitle(ex.getDto().getReason().name());
        pb.setProperty(ProblemDetailProperty.FORM_TITLE, ex.getDto().getFormTitle());

        return pb;
    }

    @ExceptionHandler(FormResponseAlreadySubmittedException.class)
    public ProblemDetail handleFormResponseAlreadySubmittedException(FormResponseAlreadySubmittedException ex) {

        log.error("FormResponseAlreadySubmittedException occurred: {}", ex.getDto().getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getDto().getMessage()
        );

        pb.setTitle(ex.getDto().getReason().name());
        pb.setProperty(ProblemDetailProperty.FORM_TITLE, ex.getDto().getFormTitle());

        return pb;
    }

    @ExceptionHandler(FormAccessorNotFoundException.class)
    public ProblemDetail handleFormAccessorNotFoundException(FormAccessorNotFoundException ex) {

        log.error("FormAccessorNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FORM_ACCESSOR_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(FormNotFoundException.class)
    public ProblemDetail handleFormNotFoundException(FormNotFoundException ex) {

        log.error("FormNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FORM_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(QuestionNotFoundException.class)
    public ProblemDetail handleQuestionNotFoundException(QuestionNotFoundException ex) {

        log.error("QuestionNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.QUESTION_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(OptionNotFoundException.class)
    public ProblemDetail handleOptionNotFoundException(OptionNotFoundException ex) {

        log.error("OptionNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.OPTION_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(FormDefaultSettingsNotFoundException.class)
    public ProblemDetail handleFormDefaultSettingsNotFoundException(FormDefaultSettingsNotFoundException ex) {

        log.error("FormDefaultSettingsNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FORM_DEFAULT_SETTINGS_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(BadRequestException ex) {

        log.error("BadRequestException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.BAD_REQUEST);

        return pb;
    }

    @ExceptionHandler(FormNotPublishedException.class)
    public ProblemDetail handleFormNotPublishedException(FormNotPublishedException ex) {

        log.error("FormNotPublishedException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FORM_NOT_PUBLISHED);

        return pb;
    }

    @ExceptionHandler(JsonParsingException.class)
    public ProblemDetail handleJsonParsingException(JsonParsingException ex) {

        log.error("JsonParsingException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.BAD_JSON);

        return pb;
    }

    @ExceptionHandler(FileTypeNotFoundException.class)
    public ProblemDetail handleFileTypeNotFoundException(FileTypeNotFoundException ex) {

        log.error("FileTypeNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FILE_TYPE_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(TemplateNotFoundException.class)
    public ProblemDetail handleTemplateNotFoundException(TemplateNotFoundException ex) {

        log.error("TemplateNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.TEMPLATE_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeignException(FeignException ex) {
        var pd = JsonUtil.jsonToObj(ex.contentUTF8(), ProblemDetail.class);

        log.error("FeignException occurred: {}", pd.getDetail());

        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleInternalSystemError(Exception ex) {

        log.error("An unexpected internal error occurred: {}", ex.getMessage(), ex);

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred."
        );

        pb.setTitle(ProblemDetailTitle.INTERNAL_SERVER_ERROR);

        return pb;
    }
}
