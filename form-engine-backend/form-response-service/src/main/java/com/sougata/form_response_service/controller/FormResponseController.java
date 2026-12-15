package com.sougata.form_response_service.controller;

import com.sougata.form_engine.dto.form.FormResponseCountDto;
import com.sougata.form_engine.dto.form.FormResponseSummariesDto;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDto;
import com.sougata.form_engine.dto.formResponse.question.ResponseByQuestionResponse;
import com.sougata.form_engine.dto.formResponse.question.ResponseQuestionDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryResDto;
import com.sougata.form_response_service.service.FormResponseService;
import jakarta.ws.rs.QueryParam;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1/form-responses")
@RequiredArgsConstructor
public class FormResponseController {

    private final FormResponseService formResponseService;

    @GetMapping(path = "{formId}/form-response-count")
    public FormResponseCountDto getFormResponseCount(
            @PathVariable("formId") UUID formId
    ) {
        return formResponseService.getFormResponseCount(formId);
    }

    @GetMapping(path = "{formId}/response-summaries")
    public ResponseSummaryResDto getResponseSummaries(
            @PathVariable("formId") UUID formId
    ) {
        return formResponseService.getResponseSummaries(formId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/response-summary")
    public ResponseSummaryDto<?> getResponseSummary(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            Pageable pageable
    ) {
        return formResponseService.getResponseSummary(formId, questionId, pageable);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/form-response-summaries", params = {"formResponsesIdentifier"})
    public FormResponseSummariesDto getFormResponseSummaries(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestParam("formResponsesIdentifier") String formResponsesIdentifier,
            Pageable pageable
    ) {
        return formResponseService.getFormResponseSummaries(formId, questionId, formResponsesIdentifier, pageable);
    }

    @GetMapping(path = "{formId}/responses/{formResponseId}")
    public FormResponseIndividualDto getIndividualFormResponse(
            @PathVariable("formId") UUID formId,
            @PathVariable("formResponseId") UUID formResponseId
    ) {
        return formResponseService.getIndividualFormResponse(formId, formResponseId);
    }

    // Page number starts from 0
    // Cached in service
    @GetMapping(path = "{formId}/responses", params = {"page"})
    public FormResponseIndividualDto getIndividualFormResponseByPage(
            @PathVariable("formId") UUID formId,
            @QueryParam("page") Long page
    ) {
        return formResponseService.getIndividualFormResponseByPage(formId, page);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/response")
    public ResponseQuestionDto<? extends ResponseByQuestionResponse> getResponseByQuestion(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestParam Map<String, String> extraParams,
            Pageable pageable
    ) {
        return formResponseService.getResponseByQuestion(formId, questionId, extraParams, pageable);
    }

}
