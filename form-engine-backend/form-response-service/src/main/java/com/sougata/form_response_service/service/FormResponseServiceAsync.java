package com.sougata.form_response_service.service;

import com.sougata.form_engine.dto.form.FormResponseCountDto;
import com.sougata.form_engine.dto.form.FormResponseSummariesDto;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDto;
import com.sougata.form_engine.dto.formResponse.question.ResponseByQuestionResponse;
import com.sougata.form_engine.dto.formResponse.question.ResponseQuestionDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryResDto;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface FormResponseServiceAsync {

    CompletableFuture<ResponseSummaryResDto> getResponseSummaries(UUID formId);

    CompletableFuture<ResponseSummaryDto<?>> getResponseSummary(UUID formId, Long questionId, Pageable pageable);

    CompletableFuture<FormResponseSummariesDto> getFormResponseSummaries(UUID formId, Long questionId, String formResponsesIdentifier, Pageable pageable);

    CompletableFuture<FormResponseIndividualDto> getIndividualFormResponse(UUID formId, UUID formResponseId);

    CompletableFuture<FormResponseIndividualDto> getIndividualFormResponseByPage(UUID formId, Long page);

    CompletableFuture<ResponseQuestionDto<? extends ResponseByQuestionResponse>> getResponseByQuestion(UUID formId, Long questionId, Map<String, String> extraParams, Pageable pageable);

    CompletableFuture<FormResponseCountDto> getFormResponseCount(UUID formId);

}
