package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.*;
import com.sougata.form_engine.constant.cache.CommonCacheNames;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.constant.cache.QuestionCacheNames;
import com.sougata.form_engine.constant.messaging.MessagingChannelNames;
import com.sougata.form_engine.dto.form.*;
import com.sougata.form_engine.dto.messaging.FormDeletedMessage;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.template.TemplateDetails;
import com.sougata.form_engine.exception.*;
import com.sougata.form_service.configuration.AppConfiguration;
import com.sougata.form_service.feignClient.AuthServiceFeignClient;
import com.sougata.form_service.feignClient.FormDataServiceFeignClient;
import com.sougata.form_service.feignClient.FormResponseServiceFeignClient;
import com.sougata.form_service.model.formSchema.*;
import com.sougata.form_service.repository.formSchema.FormDefaultSettingsRepository;
import com.sougata.form_service.repository.formSchema.FormRepository;
import com.sougata.form_service.service.formSchema.FormService;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.service.formSchema.QuestionServiceCached;
import com.sougata.form_service.service.formSchema.questionManager.QuestionManagerFactory;
import com.sougata.form_service.util.CacheUtil;
import com.sougata.form_service.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;
    private final FormResponseServiceFeignClient formResponseServiceFeignClient;
    private final FormDataServiceFeignClient formDataServiceFeignClient;
    private final FormServiceCached formServiceCached;
    private final QuestionManagerFactory questionManagerFactory;
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final AppConfiguration appConfiguration;
    private final RedissonClient redissonClient;
    private final QuestionServiceCached questionServiceCached;
    private final FormDefaultSettingsRepository formDefaultSettingsRepository;
    private final AuthServiceFeignClient authServiceFeignClient;

    @Override
    @Transactional
    public FormInfoDto createForm(UUID userId) {

        log.info("Creating form for userId: {}", userId);

        var newForm = new Form();

        log.info("Fetching default form settings for userId: {}", userId);

        var defaultSettings = formServiceCached.getDefaultFormSettings(userId);

        log.info("Fetched default form settings for userId: {}, defaultSettings: {}", userId, defaultSettings);

        var newFormGeneralSettings = new FormGeneralSettings();
        var newFormPresentationSettings = new FormPresentationSettings();
        var newFormQuizSettings = new FormQuizSettings();
        var newFormResponseSettings = new FormResponseSettings();

        newFormGeneralSettings.setForm(newForm);
        newFormPresentationSettings.setForm(newForm);
        newFormQuizSettings.setForm(newForm);
        newFormResponseSettings.setForm(newForm);

        newFormResponseSettings.setEmailCollectionOption(defaultSettings.getDefaultEmailCollectionOption());

        log.info("Fetching user summary for userId: {}", userId);

        var userSummary = authServiceFeignClient.getUserSummary(userId.toString(), UserIdType.ID);

        log.info("Fetched user summary for userId: {}, userSummary: {}", userId, userSummary);

        var formOwner = new FormAccessor();
        formOwner.setForm(newForm);
        formOwner.setUserEmailId(userSummary.getEmail());
        formOwner.setRole(FormAccessorRole.OWNER);

        newForm.setUserId(userId);
        newForm.setName("Untitled form");
        newForm.setLastOpenedOn(Instant.now());
        newForm.setFormAccessors(List.of(formOwner));

        newForm.setFormGeneralSettings(newFormGeneralSettings);
        newForm.setFormPresentationSettings(newFormPresentationSettings);
        newForm.setFormQuizSettings(newFormQuizSettings);
        newForm.setFormResponseSettings(newFormResponseSettings);

        log.info("Saving new form for userId: {}, newForm: {}", userId, newForm);

        var savedForm = formRepository.save(newForm);

        log.info("Saved new form for userId: {}, savedForm: {}", userId, savedForm);

        var formInfo = MappingUtil.toFormInfo(savedForm);

        addFirstInRecentForms(userId, formInfo);
        putFormInfo(formInfo);

        log.info("Returning form info for userId: {}, formInfo: {}", userId, formInfo);

        return formInfo;
    }

    @Override
    @Transactional
    public FormInfoDto copyForm(UUID formId, CopyFormReqDto req, UUID userId) {

        log.info("Copying form for userId: {}", userId);

        log.info("Fetching form details for formId: {}", formId);

        var referenceFormDetails = formServiceCached.getFormDetails(formId);

        log.info("Fetched form details for formId: {}", formId);

        var referenceFormGeneralSettings = referenceFormDetails.getFormInfo().getGeneralSettings();
        var referenceFormPresentationSettings = referenceFormDetails.getFormInfo().getPresentationSettings();
        var referenceFormQuizSettings = referenceFormDetails.getFormInfo().getQuizSettings();
        var referenceFormResponseSettings = referenceFormDetails.getFormInfo().getResponseSettings();

        var newForm = new Form();

        var newFormGeneralSettings = new FormGeneralSettings();
        var newFormPresentationSettings = new FormPresentationSettings();
        var newFormQuizSettings = new FormQuizSettings();
        var newFormResponseSettings = new FormResponseSettings();

        newFormGeneralSettings.setForm(newForm);
        newFormGeneralSettings.setPublished(referenceFormGeneralSettings.getPublished());
        newFormGeneralSettings.setAcceptingResponse(referenceFormGeneralSettings.getAcceptingResponse());
        newFormGeneralSettings.setNotAcceptingResponseMessage(referenceFormGeneralSettings.getNotAcceptingResponseMessage());
        newFormGeneralSettings.setStopAcceptingResponseOn(referenceFormGeneralSettings.getStopAcceptingResponseOn());
        newFormGeneralSettings.setResponseLimit(referenceFormGeneralSettings.getResponseLimit());

        newFormPresentationSettings.setForm(newForm);
        newFormPresentationSettings.setShowProgressBar(referenceFormPresentationSettings.getShowProgressBar());
        newFormPresentationSettings.setShuffleQuestionOrder(referenceFormPresentationSettings.getShuffleQuestionOrder());
        newFormPresentationSettings.setResponseSavedConfirmationMessage(referenceFormPresentationSettings.getResponseSavedConfirmationMessage());
        newFormPresentationSettings.setShowLinkToSubmitAnotherResponse(referenceFormPresentationSettings.getShowLinkToSubmitAnotherResponse());
        newFormPresentationSettings.setShareResponseSummaryWithResponders(referenceFormPresentationSettings.getShareResponseSummaryWithResponders());
        newFormPresentationSettings.setDisableAutoSaveForAllRespondents(referenceFormPresentationSettings.getDisableAutoSaveForAllRespondents());

        newFormQuizSettings.setForm(newForm);
        newFormQuizSettings.setIsQuiz(referenceFormQuizSettings.getIsQuiz());
        newFormQuizSettings.setReleaseMarksOption(referenceFormQuizSettings.getReleaseMarksOption());
        newFormQuizSettings.setRespondersCanSeeIncorrectAnswers(referenceFormQuizSettings.getRespondersCanSeeIncorrectAnswers());
        newFormQuizSettings.setRespondersCanSeeCorrectAnswers(referenceFormQuizSettings.getRespondersCanSeeCorrectAnswers());
        newFormQuizSettings.setRespondersCanSeePointsReceived(referenceFormQuizSettings.getRespondersCanSeePointsReceived());
        newFormQuizSettings.setQuestionPointValue(referenceFormQuizSettings.getQuestionPointValue());

        newFormResponseSettings.setForm(newForm);
        newFormResponseSettings.setEmailCollectionOption(referenceFormResponseSettings.getEmailCollectionOption());
        newFormResponseSettings.setResponseCopySendOption(referenceFormResponseSettings.getResponseCopySendOption());
        newFormResponseSettings.setIsResponseEditable(referenceFormResponseSettings.getIsResponseEditable());
        newFormResponseSettings.setSingleResponseOnly(referenceFormResponseSettings.getSingleResponseOnly());

        log.info("Fetching user summary for userId: {}", userId);

        var userSummary = authServiceFeignClient.getUserSummary(userId.toString(), UserIdType.ID);

        log.info("Fetched user summary for userId: {}, userSummary: {}", userId, userSummary);

        var formOwner = new FormAccessor();
        formOwner.setForm(newForm);
        formOwner.setUserEmailId(userSummary.getEmail());
        formOwner.setRole(FormAccessorRole.OWNER);

        newForm.setUserId(userId);
        newForm.setName(req.getFormName());
        newForm.setTitle(referenceFormDetails.getFormInfo().getTitle());
        newForm.setDescription(referenceFormDetails.getFormInfo().getDescription());
        newForm.setLastOpenedOn(Instant.now());
        newForm.setFormAccessors(List.of(formOwner));

        newForm.setFormGeneralSettings(newFormGeneralSettings);
        newForm.setFormPresentationSettings(newFormPresentationSettings);
        newForm.setFormQuizSettings(newFormQuizSettings);
        newForm.setFormResponseSettings(newFormResponseSettings);

        log.info("Saving copied form for userId: {}, newForm: {}", userId, newForm);

        var savedForm = formRepository.save(newForm);

        log.info("Saved copied form for userId: {}, savedForm: {}", userId, savedForm);

        var questions = new ArrayList<QuestionDetailsDto>();

        log.info("Copying questions for formId: {}, userId: {}", formId, userId);

        referenceFormDetails.getQuestions().forEach(q -> {
            var manager = questionManagerFactory.get(q.getQuestionType());
            var addUpdateReq = manager.toQuestionAddReq(q);

            log.info("Copying question for formId: {}, questionId: {}, userId: {}", formId, q.getId(), userId);

            var qDetails = manager.create(savedForm.getId(), userId, addUpdateReq);

            log.info("Copied question for formId: {}, questionId: {}, userId: {}, newQuestionId: {}", formId, q.getId(), userId, qDetails.getId());

            questions.add(qDetails);
        });

        questions.sort(Comparator.comparingInt(QuestionDetailsDto::getOrderIndex));

        var formInfo = MappingUtil.toFormInfo(savedForm);
        var formDetails = new FormDetailsDto(formInfo, questions);

        addFirstInRecentForms(userId, formInfo);
        putFormInfo(formInfo);
        putFormDetails(formDetails);

        log.info("Returning copied form info for userId: {}, formInfo: {}", userId, formInfo);

        return formInfo;
    }

    @Override
    public FormInfoDto updateForm(UUID formId, FormUpdateReqDto dto, UUID userId) {

        log.info("Updating form for formId: {}, userId: {}, updateFields: {}", formId, userId, dto.getUpdateFields());

        var formToUpdate = getFormById(formId);

        var formToUpdateGeneralSettings = formToUpdate.getFormGeneralSettings();
        var formToUpdatePresentationSettings = formToUpdate.getFormPresentationSettings();
        var formToUpdateQuizSettings = formToUpdate.getFormQuizSettings();
        var formToUpdateResponseSettings = formToUpdate.getFormResponseSettings();

        var dtoGeneralSettings = dto.getGeneralSettingsUpdateReq();
        var dtoPresentationSettings = dto.getPresentationSettingsUpdateReq();
        var dtoQuizSettings = dto.getQuizSettingsUpdateReq();
        var dtoResponseSettings = dto.getResponseSettingsUpdateReq();

        dto.getUpdateFields().forEach(field -> {
            switch (field) {
                case FormUpdateReqDto.Fields.name -> formToUpdate.setName(dto.getName());
                case FormUpdateReqDto.Fields.title -> formToUpdate.setTitle(dto.getTitle());
                case FormUpdateReqDto.Fields.description -> formToUpdate.setDescription(dto.getDescription());

                case FormUpdateReqDto.Fields.generalSettingsUpdateReq ->
                        dtoGeneralSettings.getUpdateFields().forEach(settingsField -> {
                            switch (settingsField) {
                                case FormGeneralSettingsUpdateReqDto.Fields.published ->
                                        formToUpdateGeneralSettings.setPublished(dtoGeneralSettings.getPublished());
                                case FormGeneralSettingsUpdateReqDto.Fields.acceptingResponse ->
                                        formToUpdateGeneralSettings.setAcceptingResponse(dtoGeneralSettings.getAcceptingResponse());
                                case FormGeneralSettingsUpdateReqDto.Fields.canAnyoneEdit -> {
                                    formToUpdateGeneralSettings.setCanAnyoneEdit(dtoGeneralSettings.getCanAnyoneEdit());

                                    if (dtoGeneralSettings.getCanAnyoneEdit()) {
                                        formToUpdateGeneralSettings.setCanAnyoneRespond(true);
                                    }
                                }
                                case FormGeneralSettingsUpdateReqDto.Fields.canAnyoneRespond ->
                                        formToUpdateGeneralSettings.setCanAnyoneRespond(dtoGeneralSettings.getCanAnyoneRespond());
                                case FormGeneralSettingsUpdateReqDto.Fields.notAcceptingResponseMessage ->
                                        formToUpdateGeneralSettings.setNotAcceptingResponseMessage(dtoGeneralSettings.getNotAcceptingResponseMessage());
                                case FormGeneralSettingsUpdateReqDto.Fields.stopAcceptingResponseOn ->
                                        formToUpdateGeneralSettings.setStopAcceptingResponseOn(dtoGeneralSettings.getStopAcceptingResponseOn());
                                case FormGeneralSettingsUpdateReqDto.Fields.responseLimit ->
                                        formToUpdateGeneralSettings.setResponseLimit(dtoGeneralSettings.getResponseLimit());
                            }
                        });

                case FormUpdateReqDto.Fields.presentationSettingsUpdateReq ->
                        dtoPresentationSettings.getUpdateFields().forEach(settingsField -> {
                            switch (settingsField) {
                                case FormPresentationSettingsUpdateReqDto.Fields.showProgressBar ->
                                        formToUpdatePresentationSettings.setShowProgressBar(dtoPresentationSettings.getShowProgressBar());
                                case FormPresentationSettingsUpdateReqDto.Fields.shuffleQuestionOrder ->
                                        formToUpdatePresentationSettings.setShuffleQuestionOrder(dtoPresentationSettings.getShuffleQuestionOrder());
                                case FormPresentationSettingsUpdateReqDto.Fields.responseSavedConfirmationMessage ->
                                        formToUpdatePresentationSettings.setResponseSavedConfirmationMessage(dtoPresentationSettings.getResponseSavedConfirmationMessage());
                                case FormPresentationSettingsUpdateReqDto.Fields.showLinkToSubmitAnotherResponse ->
                                        formToUpdatePresentationSettings.setShowLinkToSubmitAnotherResponse(dtoPresentationSettings.getShowLinkToSubmitAnotherResponse());
                                case FormPresentationSettingsUpdateReqDto.Fields.shareResponseSummaryWithResponders ->
                                        formToUpdatePresentationSettings.setShareResponseSummaryWithResponders(dtoPresentationSettings.getShareResponseSummaryWithResponders());
                                case FormPresentationSettingsUpdateReqDto.Fields.disableAutoSaveForAllRespondents ->
                                        formToUpdatePresentationSettings.setDisableAutoSaveForAllRespondents(dtoPresentationSettings.getDisableAutoSaveForAllRespondents());
                            }
                        });

                case FormUpdateReqDto.Fields.quizSettingsUpdateReq ->
                        dtoQuizSettings.getUpdateFields().forEach(settingsField -> {
                            switch (settingsField) {
                                case FormQuizSettingsUpdateReqDto.Fields.isQuiz ->
                                        formToUpdateQuizSettings.setIsQuiz(dtoQuizSettings.getIsQuiz());
                                case FormQuizSettingsUpdateReqDto.Fields.releaseMarksOption ->
                                        formToUpdateQuizSettings.setReleaseMarksOption(dtoQuizSettings.getReleaseMarksOption());
                                case FormQuizSettingsUpdateReqDto.Fields.respondersCanSeeIncorrectAnswers ->
                                        formToUpdateQuizSettings.setRespondersCanSeeIncorrectAnswers(dtoQuizSettings.getRespondersCanSeeIncorrectAnswers());
                                case FormQuizSettingsUpdateReqDto.Fields.respondersCanSeeCorrectAnswers ->
                                        formToUpdateQuizSettings.setRespondersCanSeeCorrectAnswers(dtoQuizSettings.getRespondersCanSeeCorrectAnswers());
                                case FormQuizSettingsUpdateReqDto.Fields.respondersCanSeePointsReceived ->
                                        formToUpdateQuizSettings.setRespondersCanSeePointsReceived(dtoQuizSettings.getRespondersCanSeePointsReceived());
                                case FormQuizSettingsUpdateReqDto.Fields.questionPointValue ->
                                        formToUpdateQuizSettings.setQuestionPointValue(dtoQuizSettings.getQuestionPointValue());
                            }
                        });

                case FormUpdateReqDto.Fields.responseSettingsUpdateReq ->
                        dtoResponseSettings.getUpdateFields().forEach(settingsField -> {
                            switch (settingsField) {
                                case FormResponseSettingsUpdateReqDto.Fields.emailCollectionOption -> {
                                    formToUpdateResponseSettings.setEmailCollectionOption(dtoResponseSettings.getEmailCollectionOption());

                                    formToUpdateGeneralSettings.setResponderNeedsToBeAuthenticated(
                                            dtoResponseSettings.getEmailCollectionOption() == FormEmailCollectionOption.VERIFIED
                                    );
                                }
                                case FormResponseSettingsUpdateReqDto.Fields.responseCopySendOption -> {

                                    var emailCollectionOption = dtoResponseSettings.getUpdateFields().contains(FormResponseSettingsUpdateReqDto.Fields.emailCollectionOption)
                                            ? dtoResponseSettings.getEmailCollectionOption()
                                            : formToUpdateResponseSettings.getEmailCollectionOption();

                                    if (emailCollectionOption == FormEmailCollectionOption.OFF && dtoResponseSettings.getResponseCopySendOption() != ResponseCopySendOption.OFF) {
                                        throw new BadRequestException("Enable email collection to allow sending response copies.");
                                    }

                                    formToUpdateResponseSettings.setResponseCopySendOption(dtoResponseSettings.getResponseCopySendOption());
                                }
                                case FormResponseSettingsUpdateReqDto.Fields.isResponseEditable ->
                                        formToUpdateResponseSettings.setIsResponseEditable(dtoResponseSettings.getIsResponseEditable());
                                case FormResponseSettingsUpdateReqDto.Fields.singleResponseOnly ->
                                        formToUpdateResponseSettings.setSingleResponseOnly(dtoResponseSettings.getSingleResponseOnly());
                            }
                        });
            }
        });

        log.info("Saving updated form for formId: {}, userId: {}, updatedForm: {}", formId, userId, formToUpdate);

        var savedForm = formRepository.save(formToUpdate);

        log.info("Saved updated form for formId: {}, userId: {}, savedForm: {}", formId, userId, savedForm);

        var formInfo = MappingUtil.toFormInfo(savedForm);

        updateRecentForms(userId, formInfo);
        updateFormDetails(formInfo);
        putFormInfo(formInfo);

        log.info("Returning updated form info for formId: {}, userId: {}, formInfo: {}", formId, userId, formInfo);

        return formInfo;
    }

    @Override
    @Transactional
    public FormDetailsDto getForm(UUID formId, UUID userId) {

        var currTime = Instant.now();

        log.info("Updating last opened time for formId: {}", formId);

        formRepository.updateLastOpenedOn(formId, currTime);

        log.info("Updated last opened time for formId: {}", formId);

        var recentFormsCacheKey = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, userId);
        var formSummariesCached = (FormSummariesDto) redisTemplate.opsForValue().get(recentFormsCacheKey);

        if (formSummariesCached != null) {

            formSummariesCached.getForms().forEach(f -> {
                if (f.getId().equals(formId)) {
                    f.setLastOpenedOn(currTime);
                }
            });
            formSummariesCached.getForms().sort(Comparator.comparing(FormSummaryDto::getLastOpenedOn, Comparator.reverseOrder()));

            redisTemplate.opsForValue().set(recentFormsCacheKey, formSummariesCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }

        var formDetailsCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);
        var formDetailsCached = (FormDetailsDto) redisTemplate.opsForValue().get(formDetailsCacheKey);

        if (formDetailsCached != null) {

            formDetailsCached.getFormInfo().setLastOpenedOn(currTime);

            redisTemplate.opsForValue().set(formDetailsCacheKey, formDetailsCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }

        var formInfoCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_INFO, formId);
        var prevFormInfoCached = (FormInfoDto) redisTemplate.opsForValue().get(formInfoCacheKey);

        if (prevFormInfoCached != null) {

            prevFormInfoCached.setLastOpenedOn(currTime);

            redisTemplate.opsForValue().set(formInfoCacheKey, prevFormInfoCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }

        log.info("Fetching form details for formId: {}", formId);

        var formDetails = formServiceCached.getFormDetails(formId);

        log.info("Fetched form details for formId: {}, formDetails: {}", formId, formDetails);

        return formDetails;
    }

    @Override
    public FormDetailsDto viewForm(UUID formId, UUID userId, String clientIps) {

        log.info("Fetching form details for formId: {}", formId);

        var formDetails = formServiceCached.getFormDetails(formId);

        log.info("Fetched form details for formId: {}, formDetails: {}", formId, formDetails);

        if (!formDetails.getFormInfo().getGeneralSettings().getPublished()) {
            throw new FormNotPublishedException("We're sorry. This document is not published.");
        }

        var formResponseCountRedisKey = CommonCacheNames.FORM_RESPONSE_COUNT + "::" + formDetails.getFormInfo().getId();

        log.info("Fetching form response count from Redis for formId: {}", formId);

        var formResponseCountString = stringRedisTemplate.opsForValue().get(formResponseCountRedisKey);
        Long formResponseCount;

        if (formResponseCountString == null) {

            log.info("Form response count not found in Redis for formId: {}, fetching from FormResponseService", formId);

            formResponseCount = formResponseServiceFeignClient.getFormResponseCountInternal(formDetails.getFormInfo().getId()).getCount();

            log.info("Fetched form response count from FormResponseService for formId: {}, count: {}", formId, formResponseCount);

            stringRedisTemplate.opsForValue().setIfAbsent(
                    formResponseCountRedisKey,
                    formResponseCount.toString(),
                    Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes())
            );
        } else {

            log.info("Fetched form response count from Redis for formId: {}, count: {}", formId, formResponseCountString);

            formResponseCount = Long.valueOf(formResponseCountString);
        }

        boolean isAcceptingDateExceeded =
                formDetails.getFormInfo().getGeneralSettings().getStopAcceptingResponseOn() != null &&
                        Instant.now().isAfter(formDetails.getFormInfo().getGeneralSettings().getStopAcceptingResponseOn());

        boolean isNumberOfResponseExceeded = formDetails.getFormInfo().getGeneralSettings().getResponseLimit() != null &&
                formResponseCount >= formDetails.getFormInfo().getGeneralSettings().getResponseLimit();

        if (!formDetails.getFormInfo().getGeneralSettings().getAcceptingResponse() || isAcceptingDateExceeded || isNumberOfResponseExceeded) {
            throw new FormNotAcceptingResponseException(
                    new ViewFormErrorResDto(
                            formDetails.getFormInfo().getTitle(),
                            ViewFormErrorReason.NOT_ACCEPTING_RESPONSE,
                            formDetails.getFormInfo().getGeneralSettings().getNotAcceptingResponseMessage()
                    )
            );
        }

        log.info("Fetching response submission status for formId: {}, userId: {}, clientIps: {}", formId, userId, clientIps);

        var isResponseAlreadySubmitted = formDataServiceFeignClient.getIsResponseAlreadySubmitted(formId, userId == null ? clientIps : userId.toString()).getIsSubmitted();

        log.info("Fetched response submission status for formId: {}, userId: {}, clientIps: {}, isResponseAlreadySubmitted: {}", formId, userId, clientIps, isResponseAlreadySubmitted);

        if (formDetails.getFormInfo().getResponseSettings().getSingleResponseOnly() && isResponseAlreadySubmitted) {
            throw new FormResponseAlreadySubmittedException(
                    new ViewFormErrorResDto(
                            formDetails.getFormInfo().getTitle(),
                            ViewFormErrorReason.RESPONSE_ALREADY_SUBMITTED,
                            "You have already submitted a response for this form."
                    )
            );
        }

        if (formDetails.getFormInfo().getPresentationSettings().getShuffleQuestionOrder()) {
            Collections.shuffle(formDetails.getQuestions());
        }

        log.info("Returning form details for formId: {}, userId: {}, formDetails: {}", formId, userId, formDetails);

        return formDetails;
    }

    @Override
    public Form getFormById(UUID id) {
        return formRepository.findById(id).orElseThrow(() -> new FormNotFoundException(id));
    }

    @Override
    @Transactional
    public SuccessMessageDto deleteForm(UUID formId, UUID userId) {

        log.info("Deleting form from database for formId: {}", formId);

        formRepository.deleteById(formId);

        log.info("Deleted form from database for formId: {}", formId);

        deleteFormFromRecentForms(userId, formId);
        deleteFormDetailsCache(formId);
        deleteFormInfoCache(formId);
        deleteFormQuestionCache(formId);

        log.info("Fetching question summaries for formId: {}", formId);

        var questionSummaries = questionServiceCached.getQuestionSummaries(formId);

        log.info("Fetched question summaries for formId: {}, questionSummaries: {}", formId, questionSummaries);

        redisTemplate.convertAndSend(
                MessagingChannelNames.FORM_DELETED,
                new FormDeletedMessage(formId, questionSummaries.getQuestions())
        );

        return new SuccessMessageDto("Form deleted successfully with ID: " + formId);
    }

    @Override
    @Transactional
    public Form createFromTemplate(TemplateDetails template, UUID userId) {

        log.info("Creating form from template for userId: {}, templateId: {}", userId, template.getId());

        var newForm = new Form();

        var newFormGeneralSettings = new FormGeneralSettings();
        var newFormPresentationSettings = new FormPresentationSettings();
        var newFormQuizSettings = new FormQuizSettings();
        var newFormResponseSettings = new FormResponseSettings();

        newFormGeneralSettings.setForm(newForm);
        newFormPresentationSettings.setForm(newForm);
        newFormQuizSettings.setForm(newForm);
        newFormResponseSettings.setForm(newForm);

        log.info("Fetching user summary for userId: {}", userId);

        var userSummary = authServiceFeignClient.getUserSummary(userId.toString(), UserIdType.ID);

        log.info("Fetched user summary for userId: {}, userSummary: {}", userId, userSummary);

        var formOwner = new FormAccessor();
        formOwner.setForm(newForm);
        formOwner.setUserEmailId(userSummary.getEmail());
        formOwner.setRole(FormAccessorRole.OWNER);

        newForm.setUserId(userId);
        newForm.setName(template.getName());
        newForm.setTitle(template.getTitle());
        newForm.setDescription(template.getDescription());
        newForm.setLastOpenedOn(Instant.now());
        newForm.setFormAccessors(List.of(formOwner));

        newForm.setFormGeneralSettings(newFormGeneralSettings);
        newForm.setFormPresentationSettings(newFormPresentationSettings);
        newForm.setFormQuizSettings(newFormQuizSettings);
        newForm.setFormResponseSettings(newFormResponseSettings);

        log.info("Saving new form from template for userId: {}, newForm: {}", userId, newForm);

        var savedForm = formRepository.save(newForm);

        log.info("Saved new form from template for userId: {}, savedForm: {}", userId, savedForm);

        var questions = new ArrayList<QuestionDetailsDto>();

        template.getQuestionTemplates().forEach(qt -> {
            var questionManager = questionManagerFactory.get(qt.getQuestionType());

            log.info("Creating question from template for formId: {}, userId: {}, questionTemplateId: {}", savedForm.getId(), userId, qt.getId());

            var questionDetails = questionManager.createFromTemplate(qt, savedForm);

            log.info("Created question from template for formId: {}, userId: {}, questionTemplateId: {}", savedForm.getId(), userId, qt.getId());

            questions.add(questionDetails);
        });

        var formDetails = new FormDetailsDto(MappingUtil.toFormInfo(savedForm), questions);

        addFirstInRecentForms(userId, MappingUtil.toFormInfo(savedForm));
        putFormDetails(formDetails);

        log.info("Returning form created from template for userId: {}, formDetails: {}", userId, formDetails);

        return savedForm;
    }

    @Override
    public FormDefaultSettingsDto updateDefaultFormSettings(UUID userId, FormDefaultSettingsUpdateReqDto req) {

        log.info("Updating default form settings for userId: {}, updateFields: {}", userId, req.getUpdateFields());

        var defaultSettings = formDefaultSettingsRepository.findById(userId)
                .orElseThrow(() -> new FormDefaultSettingsNotFoundException(userId));

        log.info("Fetched default form settings for userId: {}, defaultSettings: {}", userId, defaultSettings);

        req.getUpdateFields().forEach(field -> {
            switch (field) {
                case FormDefaultSettingsUpdateReqDto.Fields.defaultEmailCollectionOption ->
                        defaultSettings.setDefaultEmailCollectionOption(req.getDefaultEmailCollectionOption());
                case FormDefaultSettingsUpdateReqDto.Fields.makeQuestionsRequiredByDefault ->
                        defaultSettings.setMakeQuestionsRequiredByDefault(req.getMakeQuestionsRequiredByDefault());
            }
        });

        log.info("Saving updated default form settings for userId: {}, updatedDefaultSettings: {}", userId, defaultSettings);

        var updatedDefaultSettings = formDefaultSettingsRepository.save(defaultSettings);

        log.info("Saved updated default form settings for userId: {}, updatedDefaultSettings: {}", userId, updatedDefaultSettings);

        return new FormDefaultSettingsDto(
                updatedDefaultSettings.getDefaultEmailCollectionOption(),
                updatedDefaultSettings.getMakeQuestionsRequiredByDefault()
        );
    }

    private void addFirstInRecentForms(UUID userId, FormInfoDto formInfo) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, userId);
        var formSummaries = (FormSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (formSummaries != null) {

            formSummaries.getForms().addFirst(new FormSummaryDto(formInfo.getId(), formInfo.getName(), formInfo.getLastOpenedOn()));

            redisTemplate.opsForValue().set(cacheKey, formSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void deleteFormFromRecentForms(UUID userId, UUID formId) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, userId);
        var formSummaries = (FormSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (formSummaries != null) {

            formSummaries.getForms().removeIf(f -> f.getId().equals(formId));

            redisTemplate.opsForValue().set(cacheKey, formSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void deleteFormDetailsCache(UUID formId) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);

        redisTemplate.delete(cacheKey);
    }

    private void deleteFormInfoCache(UUID formId) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_INFO, formId);

        redisTemplate.delete(cacheKey);
    }

    private void deleteFormQuestionCache(UUID formId) {
        var questionDetailsKeyPattern = CacheUtil.buildKey(QuestionCacheNames.QUESTION_DETAILS, "formId=" + formId, "*");
        var questionSummaryKeyPattern = CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARY, "formId=" + formId, "*");
        var questionSummariesKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARIES, formId);

        var rKeys = redissonClient.getKeys();

        rKeys.delete(questionSummariesKey);
        rKeys.deleteByPattern(questionDetailsKeyPattern);
        rKeys.deleteByPattern(questionSummaryKeyPattern);
    }

    private void updateRecentForms(UUID userId, FormInfoDto formInfo) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.RECENT_FORMS, userId);
        var formSummaries = (FormSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (formSummaries != null) {

            formSummaries.getForms().forEach(f -> {
                if (f.getId().equals(formInfo.getId())) {
                    f.setName(formInfo.getName());
                }
            });

            redisTemplate.opsForValue().set(cacheKey, formSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void updateFormDetails(FormInfoDto formInfo) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formInfo.getId());
        var formDetails = (FormDetailsDto) redisTemplate.opsForValue().get(cacheKey);

        if (formDetails != null) {
            formDetails.setFormInfo(formInfo);

            redisTemplate.opsForValue().set(cacheKey, formDetails, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void putFormInfo(FormInfoDto formInfo) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_INFO, formInfo.getId());

        redisTemplate.opsForValue().set(cacheKey, formInfo, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
    }

    private void putFormDetails(FormDetailsDto formDetails) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formDetails.getFormInfo().getId());

        redisTemplate.opsForValue().set(cacheKey, formDetails, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
    }

}
