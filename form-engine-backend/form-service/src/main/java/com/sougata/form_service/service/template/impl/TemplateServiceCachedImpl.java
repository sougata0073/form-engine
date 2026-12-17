package com.sougata.form_service.service.template.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.TemplateCacheNames;
import com.sougata.form_engine.dto.template.TemplateDetails;
import com.sougata.form_engine.dto.template.TemplateSummaryDto;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.template.TemplateServiceAsync;
import com.sougata.form_service.service.template.TemplateServiceCached;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TemplateServiceCachedImpl implements TemplateServiceCached {

    private final TemplateServiceAsync templateServiceAsync;
    private final CommonService commonService;

    @Override
    public List<TemplateSummaryDto> getRecentlyUsedTemplates(UUID userId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.recentlyUsedTemplatesDbLoad(userId),
                CacheUtil.buildKey(TemplateCacheNames.RECENTLY_USED_TEMPLATES, userId),
                () -> templateServiceAsync.getRecentlyUsedTemplates(userId)
        );
    }

    @Override
    public TemplateDetails getTemplateDetails(Long templateId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.templateDetailsDbLoad(templateId),
                CacheUtil.buildKey(TemplateCacheNames.TEMPLATE_DETAILS, templateId),
                () -> templateServiceAsync.getTemplateDetails(templateId)
        );
    }

    @Override
    public List<TemplateSummaryDto> getAllTemplateSummaries() {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.templateSummariesDbLoad(),
                CacheUtil.buildKey(TemplateCacheNames.TEMPLATE_SUMMARIES),
                templateServiceAsync::getAllTemplateSummaries
        );
    }
}
