package com.sougata.form_service.controller;

import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.service.formSchema.QuestionServiceCached;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/internal/forms")
@RequiredArgsConstructor
public class FormControllerInternal {

    private final FormServiceCached formServiceCached;
    private final QuestionServiceCached questionServiceCached;

    @GetMapping(path = "{formId}/info")
    public FormInfoDto getFormInfo(
            @PathVariable("formId") UUID formId
    ) {
        return formServiceCached.getFormInfo(formId);
    }

    @GetMapping(path = "{formId}/details")
    public FormDetailsDto getFormDetails(
            @PathVariable("formId") UUID formId
    ) {
        return formServiceCached.getFormDetails(formId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/summary")
    public QuestionSummaryDto getQuestionSummary(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionSummary(formId, questionId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}")
    public QuestionDetailsDto getQuestionDetails(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionDetails(formId, questionId);
    }

}
