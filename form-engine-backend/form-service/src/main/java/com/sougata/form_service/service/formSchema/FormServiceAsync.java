package com.sougata.form_service.service.formSchema;

import com.sougata.form_engine.dto.form.FormDefaultSettingsDto;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.form.FormSummariesDto;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface FormServiceAsync {

    CompletableFuture<FormInfoDto> loadFormInfoFromDb(UUID formId);

    CompletableFuture<FormDetailsDto> loadFormDetailsFromDb(UUID formId);

    CompletableFuture<FormDefaultSettingsDto> loadDefaultFormSettingsFromDb(UUID userId);

    CompletableFuture<FormSummariesDto> getRecentForms(UUID userId);

}
