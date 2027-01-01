package com.sougata.form_response_service.service.impl;

import com.sougata.form_engine.dto.form.FormResponseCountDto;
import com.sougata.form_engine.dto.form.FormResponseSummariesDto;
import com.sougata.form_engine.dto.form.FormResponseSummaryDto;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDto;
import com.sougata.form_engine.dto.formResponse.question.ResponseByQuestionResponse;
import com.sougata.form_engine.dto.formResponse.question.ResponseQuestionDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryResDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.exception.FormResponsePageNotFoundException;
import com.sougata.form_response_service.feignClient.FormDataServiceFeignClient;
import com.sougata.form_response_service.feignClient.FormServiceFeignClient;
import com.sougata.form_response_service.repository.FormResponseIndividualRepository;
import com.sougata.form_response_service.repository.FormResponseSummaryRepository;
import com.sougata.form_response_service.service.FormResponseServiceAsync;
import com.sougata.form_response_service.service.responseManager.ResponseManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormResponseServiceAsyncImpl implements FormResponseServiceAsync {

    private final FormResponseSummaryRepository formResponseSummaryRepository;
    private final FormServiceFeignClient formServiceFeignClient;
    private final ResponseManagerFactory responseManagerFactory;
    private final FormDataServiceFeignClient formDataServiceFeignClient;
    private final FormResponseIndividualRepository formResponseIndividualRepository;

    @Override
    @Transactional(readOnly = true)
    public CompletableFuture<ResponseSummaryResDto> getResponseSummaries(UUID formId) {

        log.info("Fetching response summaries for formId: {}", formId);

        var questions = formServiceFeignClient.getFormDetails(formId).getQuestions();

        log.info("Fetched {} questions for formId: {}", questions.size(), formId);

        var questionTypeMap = questions.stream().collect(Collectors.groupingBy(QuestionDetailsDto::getQuestionType));

        log.info("Grouped questions by type for formId: {}: {}", formId, questionTypeMap.keySet());

        var result = new ArrayList<ResponseSummaryDto<?>>();

        questionTypeMap.keySet().forEach(qType -> {
            var filteredQuestions = questionTypeMap.get(qType);

            var manager = responseManagerFactory.get(qType);
            var summaries = manager.getResponseSummaries(formId, filteredQuestions);

            if (summaries != null) {
                result.addAll(summaries);
            }
        });

        result.sort(Comparator.comparingInt(ResponseSummaryDto::getOrderIndex));

        log.info("Returning response summaries for formId: {}", formId);

        return CompletableFuture.completedFuture(new ResponseSummaryResDto(result));
    }

    @Override
    public CompletableFuture<ResponseSummaryDto<?>> getResponseSummary(UUID formId, Long questionId, Pageable pageable) {

        log.info("Fetching response summary for formId: {}, questionId: {}", formId, questionId);

        var question = formServiceFeignClient.getQuestionDetailsInternal(formId, questionId);
        var manager = responseManagerFactory.get(question.getQuestionType());

        var resSummary = manager.getResponseSummary(questionId, question, pageable);

        resSummary.setQuestionId(question.getId());
        resSummary.setQuestion(question.getQuestion());
        resSummary.setOrderIndex(question.getOrderIndex());
        resSummary.setQuestionType(question.getQuestionType());

        log.info("Returning response summary for formId: {}, questionId: {}", formId, questionId);

        return CompletableFuture.completedFuture(resSummary);
    }

    @Override
    public CompletableFuture<FormResponseSummariesDto> getFormResponseSummaries(UUID formId, Long questionId, String formResponsesIdentifier, Pageable pageable) {

        log.info("Fetching form response summaries for formId: {}, questionId: {}, formResponsesIdentifier: {}", formId, questionId, formResponsesIdentifier);

        var questionSummary = formServiceFeignClient.getQuestionSummaryInternal(formId, questionId);
        var manager = responseManagerFactory.get(questionSummary.getQuestionType());

        var resAndUserIds = manager.getFormResponseAndUserIds(formId, questionId, formResponsesIdentifier, pageable);

        log.info("Fetched {} form response and user IDs for formId: {}, questionId: {}", resAndUserIds.size(), formId, questionId);

        var formResponseSummaries = new ArrayList<FormResponseSummaryDto>();

        resAndUserIds.forEach(tuple -> {
            var responseId = tuple.get("responseId", UUID.class);
            var responderId = tuple.get("responderId", String.class);
            var responderEmail = tuple.get("responderEmail", String.class);

            UUID responderIdUUID = null;

            try {
                responderIdUUID = UUID.fromString(responderId);
            } catch (RuntimeException ignored) {

            }

            formResponseSummaries.add(
                    new FormResponseSummaryDto(
                            responseId,
                            responderIdUUID,
                            responderIdUUID == null ? null : responderEmail
                    )
            );
        });

        log.info("Returning form response summaries for formId: {}", formId);

        return CompletableFuture.completedFuture(new FormResponseSummariesDto(formResponseSummaries));
    }

    @Override
    public CompletableFuture<FormResponseIndividualDto> getIndividualFormResponse(UUID formId, UUID formResponseId) {

        log.info("Fetching individual form response for formId: {}, formResponseId: {}", formId, formResponseId);

        var formResponsePage = formResponseIndividualRepository.getFormResponsePageByFormResponseId(formId, formResponseId);

        if (formResponsePage == null) {
            throw new FormResponsePageNotFoundException(
                    "Form response page not found for form ID: " + formId + " and form response ID: " + formResponseId
            );
        }

        var formResponseNoPage = formDataServiceFeignClient.getFormResponse(formId, formResponseId);

        log.info("Returning individual form response for formId: {}, formResponseId: {}", formId, formResponseId);

        return CompletableFuture.completedFuture(
                new FormResponseIndividualDto(
                        formResponseNoPage.getFormResponseId(),
                        formResponsePage,
                        formResponseNoPage.getUserId(),
                        formResponseNoPage.getResponses()
                )
        );
    }

    @Override
    public CompletableFuture<FormResponseIndividualDto> getIndividualFormResponseByPage(UUID formId, Long page) {

        log.info("Fetching individual form response by page for formId: {}, page: {}", formId, page);

        var formResponseId = formResponseIndividualRepository.getFormResponseIdByFormResponsePage(formId, page);

        if (formResponseId == null) {
            throw new FormResponsePageNotFoundException(
                    "Form response page not found for form ID: " + formId + " and form response page: " + page
            );
        }

        var formResponseNoPage = formDataServiceFeignClient.getFormResponse(formId, formResponseId);

        var individualFormResponse = new FormResponseIndividualDto(
                formResponseNoPage.getFormResponseId(),
                page,
                formResponseNoPage.getUserId(),
                formResponseNoPage.getResponses()
        );

        log.info("Returning individual form response by page for formId: {}, page: {}", formId, page);

        return CompletableFuture.completedFuture(individualFormResponse);
    }

    @Override
    public CompletableFuture<ResponseQuestionDto<? extends ResponseByQuestionResponse>> getResponseByQuestion(UUID formId, Long questionId, Map<String, String> extraParams, Pageable pageable) {

        log.info("Fetching response by question for formId: {}, questionId: {}", formId, questionId);

        var qSummary = formServiceFeignClient.getQuestionSummaryInternal(formId, questionId);
        var manager = responseManagerFactory.get(qSummary.getQuestionType());

        var resByQuestion = manager.getResponseByQuestion(formId, qSummary.getId(), extraParams, pageable);

        resByQuestion.setQuestionId(qSummary.getId());
        resByQuestion.setQuestionType(qSummary.getQuestionType());

        resByQuestion.getResponses().forEach(res -> {
            res.setQuestionId(qSummary.getId());
            res.setQuestionType(qSummary.getQuestionType());
        });

        log.info("Returning response by question for formId: {}, questionId: {}", formId, questionId);

        return CompletableFuture.completedFuture(resByQuestion);
    }

    @Override
    public CompletableFuture<FormResponseCountDto> getFormResponseCount(UUID formId) {

        log.info("Fetching form response count for formId: {}", formId);

        return CompletableFuture.completedFuture(
                new FormResponseCountDto(
                        formResponseSummaryRepository.findFormResponseCountByFormId(formId)
                )
        );
    }

}
