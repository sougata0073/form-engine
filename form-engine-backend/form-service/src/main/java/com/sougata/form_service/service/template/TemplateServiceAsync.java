package com.sougata.form_service.service.template;

import com.sougata.form_engine.dto.template.TemplateDetails;
import com.sougata.form_engine.dto.template.TemplateSummaryDto;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface TemplateServiceAsync {
    CompletableFuture<List<TemplateSummaryDto>> getRecentlyUsedTemplates(UUID userId);

    CompletableFuture<TemplateDetails> getTemplateDetails(Long templateId);

    CompletableFuture<List<TemplateSummaryDto>> getAllTemplateSummaries();
}
