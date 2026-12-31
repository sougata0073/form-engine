package com.sougata.form_data_service.service.impl;

import com.sougata.form_data_service.model.FormResponse;
import com.sougata.form_data_service.model.FormResponseUser;
import com.sougata.form_data_service.repository.FormResponseRepository;
import com.sougata.form_data_service.repository.FormResponseUserRepository;
import com.sougata.form_data_service.service.FormDataServiceAsync;
import com.sougata.form_data_service.service.responseManager.ResponseManagerFactory;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDtoNoPage;
import com.sougata.form_engine.dto.formResponse.individual.QuestionResponseIndividualDto;
import com.sougata.form_engine.dto.others.IsResponseSubmittedDto;
import com.sougata.form_engine.exception.FormResponseNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FormDataServiceAsyncImpl implements FormDataServiceAsync {

    private final FormResponseRepository formResponseRepository;
    private final ResponseManagerFactory responseManagerFactory;
    private final FormResponseUserRepository formResponseUserRepository;

    @Override
    public CompletableFuture<FormResponseIndividualDtoNoPage> getFormResponse(UUID formId, UUID formResponseId) {

        log.info("Fetching form response for formId: {} and formResponseId: {}", formId, formResponseId);

        var formResponseKey = new FormResponse.PartitionKey(formId, formResponseId);

        var formResponse = formResponseRepository.findById(formResponseKey)
                .orElseThrow(
                        () -> new FormResponseNotFoundException("Form response not found for form Id: " + formId + " and form response ID: " + formResponseId)
                );

        var responseFutures = new ArrayList<CompletableFuture<List<QuestionResponseIndividualDto>>>();

        Optional.ofNullable(formResponse.getRespondedQuestionMap())
                .orElse(Collections.emptyMap())
                .entrySet()
                .stream()
                .collect(Collectors.groupingBy(Map.Entry::getValue))
                .forEach(((questionType, entries) -> {
                    var questionIds = entries.stream().map(Map.Entry::getKey).collect(Collectors.toSet());
                    var manager = responseManagerFactory.get(questionType);

                    log.info("Fetching responses for questionType: {} with questionIds: {}", questionType, questionIds);

                    responseFutures.add(manager.getResponses(formId, formResponseId, questionIds));
                }));

        var responses = CompletableFuture.allOf(responseFutures.toArray(CompletableFuture[]::new))
                .thenApply(v -> responseFutures.stream()
                        .map(CompletableFuture::join)
                        .flatMap(List::stream)
                        .toList()
                ).join();

        log.info("Successfully fetched form response for formId: {} and formResponseId: {}", formId, formResponseId);

        return CompletableFuture.completedFuture(
                new FormResponseIndividualDtoNoPage(
                        formResponse.getKey().getFormResponseId(),
                        formResponse.getResponderId(),
                        responses
                )
        );
    }

    @Override
    public CompletableFuture<IsResponseSubmittedDto> getIsResponseAlreadySubmitted(UUID formId, String responderId) {

        log.info("Checking if response is already submitted for formId: {} and responderId: {}", formId, responderId);

        return CompletableFuture.completedFuture(
                new IsResponseSubmittedDto(
                        formResponseUserRepository.existsById(new FormResponseUser.PartitionKey(formId, responderId))
                )
        );
    }

}
