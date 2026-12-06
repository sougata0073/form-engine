package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.FormAccessorRole;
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
import com.sougata.form_service.service.formSchema.FormAccessorService;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormAccessorServiceImpl implements FormAccessorService {

    private final FormServiceCached formServiceCached;
    private final RedisTemplate<String, Object> redisTemplate;
    private final AppConfiguration appConfiguration;
    private final FormAccessorRepository formAccessorRepository;
    private final AuthServiceFeignClient authServiceFeignClient;

    @Override
    public FormAccessorsDto getFormAccessors(UUID formId, Pageable pageable) {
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

        return new FormAccessorsDto(result);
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

        return SuccessMessageDto.create("Form accessor removed successfully");
    }

    @Override
    public HasFormAccessResDto hasFormAccess(UUID formId, HasFormAccessReqDto req) {
        var formInfo = formServiceCached.getFormInfo(formId);

        if (req.getNeedAccessFor() == FormAccessorRole.EDITOR && formInfo.getGeneralSettings().getCanAnyoneEdit()) {
            return new HasFormAccessResDto(true);
        }

        if (req.getNeedAccessFor() == FormAccessorRole.RESPONDER
                && (formInfo.getGeneralSettings().getCanAnyoneEdit() || formInfo.getGeneralSettings().getCanAnyoneRespond())
        ) {
            return new HasFormAccessResDto(true);
        }

        if (req.getUserEmailId() == null) {
            throw new RuntimeException("User needs to be authenticated to access this form");
        }

        var formAccessorRole = formAccessorRepository.findRoleByFormIdAndUserEmailId(formId, req.getUserEmailId())
                .orElseThrow(() -> new RuntimeException(
                        "Form accessor not found with form ID: " + formId + " accessor Email ID: " + req.getUserEmailId()
                ));

        if (req.getNeedAccessFor() == FormAccessorRole.EDITOR) {
            return new HasFormAccessResDto(formAccessorRole == FormAccessorRole.OWNER || formAccessorRole == FormAccessorRole.EDITOR);
        } else if (req.getNeedAccessFor() == FormAccessorRole.RESPONDER) {
            return new HasFormAccessResDto(formAccessorRole == FormAccessorRole.EDITOR || formAccessorRole == FormAccessorRole.RESPONDER);
        }

        return new HasFormAccessResDto(false);
    }
}
