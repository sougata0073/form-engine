package com.sougata.form_service.service.template.impl;

import com.sougata.form_engine.dto.template.TemplateSummariesDto;
import com.sougata.form_engine.dto.template.TemplateSummaryDto;
import com.sougata.form_engine.dto.template.TemplateToFormBuildResDto;
import com.sougata.form_engine.exception.TemplateNotFoundException;
import com.sougata.form_service.model.template.RecentlyUsedTemplate;
import com.sougata.form_service.repository.template.RecentlyUsedTemplateRepository;
import com.sougata.form_service.repository.template.TemplateRepository;
import com.sougata.form_service.service.formSchema.FormService;
import com.sougata.form_service.service.template.TemplateService;
import com.sougata.form_service.service.template.TemplateServiceCached;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateServiceImpl implements TemplateService {

    private final TemplateRepository templateRepository;
    private final RecentlyUsedTemplateRepository recentlyUsedTemplateRepository;
    private final TemplateServiceCached templateServiceCached;
    private final FormService formService;

    @Override
    public TemplateSummariesDto getAllTemplateSummaries(UUID userId) {

        log.info("Fetching recently used templates for userId: {}", userId);

        var recentTemplates = templateServiceCached.getRecentlyUsedTemplates(userId);

        log.info("Fetched {} recently used templates for userId: {}", recentTemplates.size(), userId);

        log.info("Fetching all template summaries from the database.");

        var allTemplates = templateServiceCached.getAllTemplateSummaries();

        log.info("Fetched {} all template summaries from the database.", allTemplates.size());

        var merged = new ArrayList<TemplateSummaryDto>();

        merged.addAll(recentTemplates);
        merged.addAll(allTemplates);

        log.info("Returning merged template summaries for userId: {}: {}", userId, merged);

        return new TemplateSummariesDto(merged);
    }

    @Override
    @Transactional
    public TemplateToFormBuildResDto buildFormFromTemplate(Long templateId, UUID userId) {

        log.info("Building form from templateId: {} for userId: {}", templateId, userId);

        var savedForm = formService.createFromTemplate(
                templateServiceCached.getTemplateDetails(templateId), userId
        );

        log.info("Saved form: {}", savedForm);

        var rt = new RecentlyUsedTemplate();

        rt.setUserId(userId);
        rt.setTemplate(
                templateRepository.findById(templateId)
                        .orElseThrow(() -> new TemplateNotFoundException(templateId))
        );

        log.info("Checking if template is recently used for userId: {} and templateId: {}", userId, templateId);

        var isRecentlyUsedTemplateExists = recentlyUsedTemplateRepository.existsByUserIdAndTemplateId(userId, templateId);

        log.info("Checked recently used template exists for userId: {} and templateId: {}", userId, templateId);

        if (isRecentlyUsedTemplateExists) {

            log.info("Template is already recently used for userId: {} and templateId: {}. Deleting existing entry.", userId, templateId);

            recentlyUsedTemplateRepository.deleteByUserAndTemplate(userId, templateId);

            log.info("Deleted existing recently used template for userId: {} and templateId: {}", userId, templateId);

        } else {

            log.info("Template is not recently used for userId: {} and templateId: {}. Checking if we need to delete old entries.", userId, templateId);

            recentlyUsedTemplateRepository.deleteOld(userId, 5);

            log.info("Deleted old recently used templates for userId: {} if any exceeded limit.", userId);

        }

        log.info("Saving new recently used template for userId: {} and templateId: {}", userId, templateId);

        recentlyUsedTemplateRepository.save(rt);

        log.info("Saved new recently used template for userId: {} and templateId: {}", userId, templateId);

        log.info("Returning TemplateToFormBuildResDto with saved form ID: {}", savedForm.getId());

        return new TemplateToFormBuildResDto(savedForm.getId());
    }

}
