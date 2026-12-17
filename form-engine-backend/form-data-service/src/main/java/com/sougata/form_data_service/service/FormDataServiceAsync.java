package com.sougata.form_data_service.service;

import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDtoNoPage;
import com.sougata.form_engine.dto.others.IsResponseSubmittedDto;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface FormDataServiceAsync {

    CompletableFuture<FormResponseIndividualDtoNoPage> getFormResponse(UUID formId, UUID formResponseId);

    CompletableFuture<IsResponseSubmittedDto> getIsResponseAlreadySubmitted(UUID formId, String responderId);
}
