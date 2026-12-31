package com.sougata.form_data_service.exception;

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

    @ExceptionHandler(FormDetailsMayChangedException.class)
    public ProblemDetail handleFormDetailsMayChangedException(FormDetailsMayChangedException ex) {

        log.error("FormDetailsMayChangedException occurred");

        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        pd.setTitle(ProblemDetailTitle.FORM_DETAILS_MAY_CHANGED);

        return pd;
    }

    @ExceptionHandler(FormSubmitException.class)
    public ProblemDetail handleFormSubmitException(FormSubmitException ex) {

        log.error("FormSubmitException occurred: {}", ex.getMessage());

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pd.setTitle(ProblemDetailTitle.FORM_CAN_NOT_BE_SUBMITTED);

        return pd;
    }

    @ExceptionHandler(FormNotPublishedException.class)
    public ProblemDetail handleFormNotPublishedException(FormNotPublishedException ex) {

        log.error("FormNotPublishedException occurred: {}", ex.getMessage());

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pd.setTitle(ProblemDetailTitle.FORM_NOT_PUBLISHED);

        return pd;
    }

    @ExceptionHandler(FormNotAcceptingResponseException.class)
    public ProblemDetail handleFormNotAcceptingResponseException(FormNotAcceptingResponseException ex) {

        log.error("FormNotAcceptingResponseException occurred: {}", ex.getMessage());

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getDto().getMessage()
        );

        pd.setTitle(ex.getDto().getReason().name());
        pd.setProperty(ProblemDetailProperty.FORM_TITLE, ex.getDto().getFormTitle());

        return pd;
    }

    @ExceptionHandler(ResponseValidationException.class)
    public ProblemDetail handleResponseValidationException(ResponseValidationException ex) {

        log.error("ResponseValidationException occurred: {}", ex.getMessage());

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pd.setTitle(ProblemDetailTitle.INVALID_RESPONSE);

        return pd;
    }

    @ExceptionHandler(FormResponseNotFoundException.class)
    public ProblemDetail handleFormResponseNotFoundException(FormResponseNotFoundException ex) {

        log.error("FormResponseNotFoundException occurred: {}", ex.getMessage());

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pd.setTitle(ProblemDetailTitle.INVALID_RESPONSE);

        return pd;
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

        var pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred."
        );

        pd.setTitle(ProblemDetailTitle.INTERNAL_SERVER_ERROR);

        return pd;
    }

}
