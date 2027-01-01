package com.sougata.form_service.service.template.impl;

import com.sougata.form_engine.dto.template.TemplateCategoryDetails;
import com.sougata.form_engine.dto.template.TemplateDetails;
import com.sougata.form_engine.dto.template.TemplateSummaryDto;
import com.sougata.form_engine.dto.template.questionTemplate.QuestionTemplateDetails;
import com.sougata.form_engine.dto.template.questionTemplate.QuestionTemplateSummary;
import com.sougata.form_engine.exception.TemplateNotFoundException;
import com.sougata.form_service.repository.template.AnyQuestionTemplateRepositoryFactory;
import com.sougata.form_service.repository.template.QuestionTemplateRepository;
import com.sougata.form_service.repository.template.RecentlyUsedTemplateRepository;
import com.sougata.form_service.repository.template.TemplateRepository;
import com.sougata.form_service.service.template.TemplateServiceAsync;
import com.sougata.form_service.service.template.questionTemplateManager.QuestionTemplateManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateServiceAsyncImpl implements TemplateServiceAsync {

    private final RecentlyUsedTemplateRepository recentlyUsedTemplateRepository;
    private final TemplateRepository templateRepository;
    private final QuestionTemplateRepository questionTemplateRepository;
    private final AnyQuestionTemplateRepositoryFactory anyTypeQuestionTemplateRepositoryFactory;
    private final QuestionTemplateManagerFactory questionTemplateManagerFactory;

    @Override
    public CompletableFuture<List<TemplateSummaryDto>> getRecentlyUsedTemplates(UUID userId) {
        return CompletableFuture.completedFuture(recentlyUsedTemplateRepository.getByUserId(userId));
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    @Override
    public CompletableFuture<TemplateDetails> getTemplateDetails(Long templateId) {

        log.info("Fetching template details for templateId: {}", templateId);

        var template = templateRepository.findById(templateId)
                .orElseThrow(() -> new TemplateNotFoundException(templateId));

        log.info("Fetched template details for templateId: {}: {}", templateId, template);

        var templateDetails = new TemplateDetails();

        templateDetails.setId(template.getId());
        templateDetails.setTitle(template.getTitle());
        templateDetails.setName(template.getName());
        templateDetails.setDescription(template.getDescription());

        var category = template.getCategory();
        templateDetails.setCategory(new TemplateCategoryDetails(category.getId(), category.getName()));

        List<QuestionTemplateDetails> questionTemplates = new ArrayList<>();

        log.info("Fetching question template summaries for templateId: {}", template.getId());

        var questions = questionTemplateRepository.findQuestionTemplateSummariesByTemplateId(template.getId());

        log.info("Fetched {} question template summaries for templateId: {}", questions.size(), template.getId());

        var questionTypeMap = questions.stream().collect(Collectors.groupingBy(QuestionTemplateSummary::getQuestionType));

        questionTypeMap.keySet().forEach(qType -> {
            var repo = anyTypeQuestionTemplateRepositoryFactory.get(qType);
            var manager = questionTemplateManagerFactory.get(qType);
            var qIds = questionTypeMap.get(qType).stream().map(QuestionTemplateSummary::getId).collect(Collectors.toList());

            log.info("Fetching question templates of type {} for templateId: {} with questionIds: {}", qType, template.getId(), qIds);

            var qs = repo.findAllById((Iterable<Object>) (Iterable<?>) qIds).stream().map(manager::toQuestionTemplateDetails).toList();

            log.info("Fetched {} question templates of type {} for templateId: {}", qs.size(), qType, template.getId());

            questionTemplates.addAll(qs);
        });

        questionTemplates.sort(Comparator.comparingInt(QuestionTemplateDetails::getOrderIndex));

        templateDetails.setQuestionTemplates(questionTemplates);

        log.info("Returning template details for templateId: {}: {}", templateId, templateDetails);

        return CompletableFuture.completedFuture(templateDetails);
    }

    @Override
    public CompletableFuture<List<TemplateSummaryDto>> getAllTemplateSummaries() {

        log.info("Fetching all template summaries from the database.");

        var templateSummaries = templateRepository.getAllTemplateSummaries();

        log.info("Fetched {} template summaries from the database.", templateSummaries.size());

        return CompletableFuture.completedFuture(templateSummaries);
    }

}
