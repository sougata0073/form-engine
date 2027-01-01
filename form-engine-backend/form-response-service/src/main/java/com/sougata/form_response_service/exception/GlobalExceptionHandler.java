package com.sougata.form_response_service.exception;

import com.sougata.form_engine.constant.ProblemDetailTitle;
import com.sougata.form_engine.exception.BadRequestException;
import com.sougata.form_engine.exception.FormResponsePageNotFoundException;
import com.sougata.form_engine.exception.InvalidFormResponseIdentifierException;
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

    @ExceptionHandler(FormResponsePageNotFoundException.class)
    public ProblemDetail handleFormResponsePageNotFoundException(FormResponsePageNotFoundException ex) {

        log.error("FormResponsePageNotFoundException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());

        pb.setTitle(ProblemDetailTitle.FORM_RESPONSE_PAGE_NOT_FOUND);

        return pb;
    }

    @ExceptionHandler(InvalidFormResponseIdentifierException.class)
    public ProblemDetail handleInvalidFormResponseIdentifierException(InvalidFormResponseIdentifierException ex) {

        log.error("InvalidFormResponseIdentifierException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());

        pb.setTitle(ProblemDetailTitle.INVALID_FORM_RESPONSES_IDENTIFIER);

        return pb;
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(BadRequestException ex) {

        log.error("BadRequestException occurred: {}", ex.getMessage());

        var pb = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());

        pb.setTitle(ProblemDetailTitle.BAD_REQUEST);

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
