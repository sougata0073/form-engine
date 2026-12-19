package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.constant.FormOwnershipFailureReason;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.dto.form.*;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import com.sougata.form_engine.dto.pgfunctionparameter.FormAccessorsInsertUpdate;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.form_engine.util.JsonUtil;
import com.sougata.form_service.configuration.AppConfiguration;
import com.sougata.form_service.feignClient.AuthServiceFeignClient;
import com.sougata.form_service.repository.formSchema.FormAccessorRepository;
import com.sougata.form_service.repository.formSchema.FormRepository;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.formSchema.FormAccessorService;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormAccessorServiceImpl implements FormAccessorService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final AppConfiguration appConfiguration;
    private final FormAccessorRepository formAccessorRepository;
    private final AuthServiceFeignClient authServiceFeignClient;
    private final FormRepository formRepository;
    private final RedissonClient redissonClient;
    private final CommonService commonService;

    @Override
    public FormAccessorsDto getFormAccessors(UUID formId, Pageable pageable) {

        Supplier<CompletableFuture<FormAccessorsDto>> dbLoaderFn = () -> {
            var formAccessors = formAccessorRepository.findAllByFormId(formId, pageable);

            var userEmailIds = formAccessors
                    .stream()
                    .map(fa -> fa.get("userEmailId", String.class))
                    .toList();

            var formAccessorsMap = formAccessors.stream().collect(Collectors.toMap(
                    fa -> fa.get("userEmailId", String.class),
                    Function.identity()
            ));

            var userSummaries = authServiceFeignClient.getUserSummaries(userEmailIds, UserIdType.EMAIL)
                    .getUserSummaries();

            var userSummariesMap = userSummaries.stream().filter(Objects::nonNull).collect(Collectors.toMap(
                    UserSummaryDto::getEmail, Function.identity()
            ));

            var result = userEmailIds.stream().map(email -> {

                var res = new FormAccessorDto();
                var userSummary = userSummariesMap.get(email);

                if (userSummary == null) {
                    res.setEmail(email);
                    res.setUserName(email);
                } else {
                    res.setUserId(userSummary.getUserId());
                    res.setEmail(userSummary.getEmail());
                    res.setUserName(userSummary.getUserName());
                    res.setGoogleId(userSummary.getGoogleId());
                    res.setAvatarUrl(userSummary.getAvatarUrl());
                }

                res.setRole(FormAccessorRole.valueOf(
                        formAccessorsMap.get(email).get("role", String.class)
                ));

                return res;
            }).toList();

            return CompletableFuture.completedFuture(new FormAccessorsDto(result));
        };

        return commonService.cacheInFlightWrapper(
                DistributedLockNames.formAccessorsDbLoad(formId, pageable),
                CacheUtil.buildKey(FormCacheNames.FORM_ACCESSORS, "formId=" + formId, "pageNumber=" + pageable.getPageNumber(), "pageSize=" + pageable.getPageSize()),
                dbLoaderFn
        );
    }

    @Override
    public SuccessMessageDto addFormAccessors(UUID formId, FormAccessorsUpdateReq req) {

        var formAccessorsInsertUpdate = new FormAccessorsInsertUpdate(
                req.getAccessors()
                        .stream()
                        .map(acc -> {
                                    var res = new FormAccessorsInsertUpdate.FormAccessorInsertUpdate();

                                    res.setEmail(acc.getEmail());
                                    res.setRole(acc.getRole());

                                    return res;
                                }
                        ).toList()
        );

        var reqJson = JsonUtil.toJson(formAccessorsInsertUpdate);

        formAccessorRepository.insertUpdateFormAccessors(formId, reqJson);

        return SuccessMessageDto.create("Form accessors added/updated successfully");
    }

    @Override
    public SuccessMessageDto updateFormAccessor(UUID formId, UUID formOwnerId, String accessorEmailId, FormAccessorUpdateReqDto updateReq) {

        var accessorToUpdate = formAccessorRepository.findByForm_IdAndUserEmailId(formId, accessorEmailId)
                .orElseThrow(() -> new RuntimeException(
                        "Form accessor not found with form ID: " + formId + " accessor Email ID: " + accessorEmailId
                ));

        if (updateReq.getUpdateFields().contains(FormAccessorUpdateReqDto.Fields.accessorRole)) {
            accessorToUpdate.setRole(updateReq.getAccessorRole());
        }

        var updatedAccessor = formAccessorRepository.save(accessorToUpdate);

        var formAccessorRoleCacheKey = CacheUtil.buildKey(
                FormCacheNames.FORM_ACCESSOR_ROLE,
                "formId=" + formId,
                "userEmailId=" + accessorEmailId
        );

        var cachedFormAccessorRole = redisTemplate.opsForValue().get(formAccessorRoleCacheKey);

        if (cachedFormAccessorRole != null) {
            redisTemplate.opsForValue().set(
                    formAccessorRoleCacheKey,
                    updatedAccessor.getRole(),
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        return SuccessMessageDto.create("Accessor with Email ID: " + accessorEmailId + " updated successfully");
    }

    @Override
    public SuccessMessageDto removeFormAccessors(UUID formId, FormAccessorsDeleteReq req) {
        formAccessorRepository.deleteByFormIdAndUserEmailIds(formId, req.getAccessorEmails());

        redisTemplate.delete(
                req.getAccessorEmails()
                        .stream()
                        .map(email ->
                                CacheUtil.buildKey(
                                        FormCacheNames.FORM_ACCESSOR_ROLE,
                                        "formId=" + formId,
                                        "userEmailId=" + email
                                )
                        )
                        .toList()
        );

        return SuccessMessageDto.create("Form accessor removed successfully");
    }

    @Transactional
    @Override
    public FormOwnershipTransferResDto transferFormOwnership(UUID formId, UUID prevOwnerId, FormOwnershipTransferReqDto req) {
        var prevOwnerSummary = authServiceFeignClient.getUserSummary(prevOwnerId.toString(), UserIdType.ID);

        UserSummaryDto newOwnerSummary;
        try {
            newOwnerSummary = authServiceFeignClient.getUserSummary(req.getNewOwnerEmail(), UserIdType.EMAIL);
        } catch (Exception ignored) {
            return new FormOwnershipTransferResDto(false, FormOwnershipFailureReason.NEW_OWNER_DONT_HAVE_ACCOUNT);
        }

        var prevFormAccessor = formAccessorRepository.findByForm_IdAndUserEmailId(formId, prevOwnerSummary.getEmail())
                .orElseThrow(
                        () -> new RuntimeException("Previous owner with email ID: " + prevOwnerSummary.getEmail() + " is not present in the accessor list")
                );
        var newFormAccessor = formAccessorRepository.findByForm_IdAndUserEmailId(formId, req.getNewOwnerEmail())
                .orElseThrow(
                        () -> new RuntimeException("New owner with email ID: " + req.getNewOwnerEmail() + " is not present in the accessor list")
                );

        formRepository.updateFormOwner(formId, newOwnerSummary.getUserId());

        prevFormAccessor.setRole(FormAccessorRole.EDITOR);
        newFormAccessor.setRole(FormAccessorRole.OWNER);

        formAccessorRepository.saveAll(List.of(prevFormAccessor, newFormAccessor));

        var recentFormsCacheKeyPrevOwner = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, prevOwnerSummary.getUserId());
        var recentFormsCacheKeyNewOwner = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, newOwnerSummary.getUserId());
        var formAccessorsCacheKeyPattern = CacheUtil.buildKey(FormCacheNames.FORM_ACCESSORS, "formId=" + formId + "::*");
        var formAccessorRoleCacheKeyPrevOwner = CacheUtil.buildKey(FormCacheNames.FORM_ACCESSOR_ROLE, "formId=" + formId, "userEmailId=" + prevOwnerSummary.getEmail());
        var formAccessorRoleCacheKeyNewOwner = CacheUtil.buildKey(FormCacheNames.FORM_ACCESSOR_ROLE, "formId=" + formId, "userEmailId=" + newOwnerSummary.getEmail());
        var formInfoCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_INFO, formId);
        var formDetailsCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);

        var recentFormsPrevOwnerCached = (FormSummariesDto) redisTemplate.opsForValue().get(recentFormsCacheKeyPrevOwner);
        var formAccessorRolePrevOwnerCached = (String) redisTemplate.opsForValue().get(formAccessorRoleCacheKeyPrevOwner);
        var formAccessorRoleNewOwnerCached = (String) redisTemplate.opsForValue().get(formAccessorRoleCacheKeyNewOwner);
        var formInfoCached = (FormInfoDto) redisTemplate.opsForValue().get(formInfoCacheKey);
        var formDetailsCached = (FormDetailsDto) redisTemplate.opsForValue().get(formDetailsCacheKey);

        if (recentFormsPrevOwnerCached != null) {
            recentFormsPrevOwnerCached.getForms().removeIf(form -> formId.equals(form.getId()));

            redisTemplate.opsForValue().set(
                    recentFormsCacheKeyPrevOwner,
                    recentFormsPrevOwnerCached,
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        if (formAccessorRolePrevOwnerCached != null) {
            redisTemplate.opsForValue().set(
                    formAccessorRoleCacheKeyPrevOwner,
                    FormAccessorRole.EDITOR.toString(),
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        if (formAccessorRoleNewOwnerCached != null) {
            redisTemplate.opsForValue().set(
                    formAccessorRoleCacheKeyNewOwner,
                    FormAccessorRole.OWNER.toString(),
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        if (formInfoCached != null) {
            formInfoCached.setUserId(newOwnerSummary.getUserId());

            redisTemplate.opsForValue().set(
                    formInfoCacheKey,
                    formInfoCached,
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        if (formDetailsCached != null) {
            formDetailsCached.getFormInfo().setUserId(newOwnerSummary.getUserId());

            redisTemplate.opsForValue().set(
                    formDetailsCacheKey,
                    formDetailsCached,
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        }

        var rKeys = redissonClient.getKeys();

        rKeys.delete(recentFormsCacheKeyNewOwner);
        rKeys.deleteByPattern(formAccessorsCacheKeyPattern);

        return new FormOwnershipTransferResDto(true, null);
    }

    @Override
    public MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(UUID formId, UUID userId, FormAccessorRole... rolesToMatch) {
        var userSummary = authServiceFeignClient.getUserSummary(userId.toString(), UserIdType.ID);

        Supplier<CompletableFuture<String>> roleDbLoaderFn = () ->
                CompletableFuture.completedFuture(
                        formAccessorRepository.findRoleByFormIdAndUserEmailId(formId, userSummary.getEmail())
                );

        var dbRole = commonService.cacheInFlightWrapper(
                DistributedLockNames.formAccessorRoleDbLoad(formId, userSummary.getEmail()),
                CacheUtil.buildKey(FormCacheNames.FORM_ACCESSOR_ROLE, "formId=" + formId, "userEmailId=" + userSummary.getEmail()),
                roleDbLoaderFn
        );

        var matches = Optional.ofNullable(dbRole).filter(formAccessorRole ->
                Arrays.stream(rolesToMatch).anyMatch(role -> role == FormAccessorRole.valueOf(formAccessorRole))
        ).isPresent();

        return new MatchesEitherFormAccessorRoleResDto(matches);
    }
}
