package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.dto.form.FormDefaultSettingsDto;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_service.repository.formSchema.FormDefaultSettingsRepository;
import com.sougata.form_service.repository.formSchema.FormRepository;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.formSchema.FormServiceAsync;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class FormServiceCachedImpl implements FormServiceCached {

    private final FormRepository formRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final FormServiceAsync formServiceAsync;
    private final FormDefaultSettingsRepository formDefaultSettingsRepository;
    private final CommonService commonService;

    private final Map<UUID, CompletableFuture<FormDetailsDto>> formDetailsInFlight = new ConcurrentHashMap<>();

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

//        var formDetailsLock = redissonClient.getLock(DistributedLockNames.formDetailsDbLoad(formId));
//        var formDetailsCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);
//
//        var future = formDetailsInFlight.computeIfAbsent(formId, id -> {
//
//            formDetailsLock.lock();
//
//            var formDetailsCached = (FormDetailsDto) redisTemplate.opsForValue().get(formDetailsCacheKey);
//
//            if (formDetailsCached != null) {
//                return CompletableFuture.completedFuture(formDetailsCached);
//            }
//
//            return formServiceAsync.loadFormDetailsFromDb(id);
//        });
//
//        try {
//
//            return future.join();
//
//        } finally {
//
//            formDetailsInFlight.remove(formId, future);
//
//            if (formDetailsLock.isHeldByCurrentThread()) {
//                formDetailsLock.unlock();
//            }
//        }
    }

    @Override
    public FormDefaultSettingsDto getDefaultFormSettings(UUID userId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.defaultFormSettingsDbLoad(userId),
                CacheUtil.buildKey(FormCacheNames.FORM_DEFAULT_SETTINGS, userId),
                () -> formServiceAsync.loadDefaultFormSettingsFromDb(userId)
        );
    }
}
