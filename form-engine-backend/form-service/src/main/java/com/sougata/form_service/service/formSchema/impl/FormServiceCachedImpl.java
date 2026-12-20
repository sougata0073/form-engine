package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.dto.form.FormDefaultSettingsDto;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.form.FormSummariesDto;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.formSchema.FormServiceAsync;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormServiceCachedImpl implements FormServiceCached {

    private final FormServiceAsync formServiceAsync;
    private final CommonService commonService;

    @Override
    public FormInfoDto getFormInfo(UUID formId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.formInfoDbLoad(formId),
                CacheUtil.buildKey(FormCacheNames.FORM_INFO, formId),
                () -> formServiceAsync.loadFormInfoFromDb(formId)
        );
    }

    @Override
    public FormDetailsDto getFormDetails(UUID formId) {

        return commonService.cacheInFlightWrapper(
                DistributedLockNames.formDetailsDbLoad(formId),
                CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId),
                () -> formServiceAsync.loadFormDetailsFromDb(formId)
        );
    }

    @Override
    public FormDefaultSettingsDto getDefaultFormSettings(UUID userId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.defaultFormSettingsDbLoad(userId),
                CacheUtil.buildKey(FormCacheNames.FORM_DEFAULT_SETTINGS, userId),
                () -> formServiceAsync.loadDefaultFormSettingsFromDb(userId)
        );
    }

    @Override
    public FormSummariesDto getRecentForms(UUID userId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.recentFormsDbLoad(userId),
                CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, userId),
                () -> formServiceAsync.getRecentForms(userId)
        );
    }
}
