package com.sougata.form_response_service.controller;

import com.sougata.form_engine.constant.HttpHeaderConstant;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1/form-responses")
@RequiredArgsConstructor
public class FormResponseController {

    private final FormResponseService formResponseService;

    @GetMapping(path = "{formId}/form-response-count")
    @PreAuthorize("@formResponseSecurityService.canGetFormResponseCount(#formId, #userId)")
    public FormResponseCountDto getFormResponseCount(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getFormResponseCount(formId);
    }

    @GetMapping(path = "{formId}/response-summaries")
    @PreAuthorize("@formResponseSecurityService.canGetResponseSummaries(#formId, #userId)")
    public ResponseSummaryResDto getResponseSummaries(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getResponseSummaries(formId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/response-summary")
    @PreAuthorize("@formResponseSecurityService.canGetResponseSummary(#formId, #userId)")
    public ResponseSummaryDto<?> getResponseSummary(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            Pageable pageable,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getResponseSummary(formId, questionId, pageable);
    }

    @GetMapping(
            path = "{formId}/questions/{questionId}/form-response-summaries",
            params = {"formResponsesIdentifier"}
    )
    @PreAuthorize("@formResponseSecurityService.canGetFormResponseSummaries(#formId, #userId)")
    public FormResponseSummariesDto getFormResponseSummaries(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestParam("formResponsesIdentifier") String formResponsesIdentifier,
            Pageable pageable,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getFormResponseSummaries(formId, questionId, formResponsesIdentifier, pageable);
    }

    @GetMapping(path = "{formId}/responses/{formResponseId}")
    @PreAuthorize("@formResponseSecurityService.canGetIndividualFormResponse(#formId, #userId)")
    public FormResponseIndividualDto getIndividualFormResponse(
            @PathVariable("formId") UUID formId,
            @PathVariable("formResponseId") UUID formResponseId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getIndividualFormResponse(formId, formResponseId);
    }

    // Page number starts from 0
    // Cached in service
    @GetMapping(path = "{formId}/responses", params = {"page"})
    @PreAuthorize("@formResponseSecurityService.canGetIndividualFormResponseByPage(#formId, #userId)")
    public FormResponseIndividualDto getIndividualFormResponseByPage(
            @PathVariable("formId") UUID formId,
            @QueryParam("page") Long page,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getIndividualFormResponseByPage(formId, page);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/response")
    @PreAuthorize("@formResponseSecurityService.canGetResponseByQuestion(#formId, #userId)")
    public ResponseQuestionDto<? extends ResponseByQuestionResponse> getResponseByQuestion(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestParam Map<String, String> extraParams,
            Pageable pageable,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formResponseService.getResponseByQuestion(formId, questionId, extraParams, pageable);
    }

}
