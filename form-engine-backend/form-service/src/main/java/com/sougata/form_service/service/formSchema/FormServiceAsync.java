package com.sougata.form_service.service.formSchema;

import com.sougata.form_engine.dto.form.FormDefaultSettingsDto;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.form.FormSummariesDto;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface FormServiceAsync {

    CompletableFuture<FormInfoDto> getFormInfo(UUID formId);

    CompletableFuture<FormDetailsDto> getFormDetails(UUID formId);

    CompletableFuture<FormDefaultSettingsDto> getDefaultFormSettings(UUID userId);

    CompletableFuture<FormSummariesDto> getRecentForms(UUID userId);

}
