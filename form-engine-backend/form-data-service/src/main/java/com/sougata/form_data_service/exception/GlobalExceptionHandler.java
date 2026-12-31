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

        var pb = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        pb.setTitle(ProblemDetailTitle.FORM_DETAILS_MAY_CHANGED);

        return pb;
    }

    @ExceptionHandler(FormSubmitException.class)
    public ProblemDetail handleFormSubmitException(FormSubmitException ex) {

        log.error("FormSubmitException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        pb.setTitle(ProblemDetailTitle.FORM_CAN_NOT_BE_SUBMITTED);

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

    @ExceptionHandler(FormNotAcceptingResponseException.class)
    public ProblemDetail handleFormNotAcceptingResponseException(FormNotAcceptingResponseException ex) {

        log.error("FormNotAcceptingResponseException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getDto().getMessage()
        );

        pb.setTitle(ex.getDto().getReason().name());
        pb.setProperty(ProblemDetailProperty.FORM_TITLE, ex.getDto().getFormTitle());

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
