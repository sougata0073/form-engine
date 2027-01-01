package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.QuestionType;
import com.sougata.form_engine.constant.cache.CommonCacheNames;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.constant.cache.QuestionCacheNames;
import com.sougata.form_engine.constant.messaging.MessagingChannelNames;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.messaging.QuestionDeleteMessage;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import com.sougata.form_engine.dto.question.details.MultipleQuestionDetailsDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.schemaaddrequest.QuestionAddReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.MultipleQuestionUpdateReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.QuestionOrderUpdateReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.QuestionUpdateReqDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummariesDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import com.sougata.form_engine.exception.QuestionNotFoundException;
import com.sougata.form_service.configuration.AppConfiguration;
import com.sougata.form_service.model.formSchema.Question;
import com.sougata.form_service.projection.QuestionIdAndOrderIndexProjection;
import com.sougata.form_service.repository.formSchema.AnyTypeQuestionRepositoryFactory;
import com.sougata.form_service.repository.formSchema.FormGeneralSettingsRepository;
import com.sougata.form_service.repository.formSchema.QuestionRepository;
import com.sougata.form_service.service.formSchema.QuestionService;
import com.sougata.form_service.service.formSchema.QuestionServiceCached;
import com.sougata.form_service.service.formSchema.questionManager.QuestionManagerFactory;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionManagerFactory questionManagerFactory;
    private final QuestionRepository questionRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final AppConfiguration appConfiguration;
    private final FormGeneralSettingsRepository formGeneralSettingsRepository;
    private final QuestionServiceCached questionServiceCached;
    private final AnyTypeQuestionRepositoryFactory anyTypeQuestionRepositoryFactory;

    @Override
    @Transactional
    public QuestionDetailsDto createQuestion(UUID formId, UUID userId, QuestionAddReqDto dto) {

        log.info("Creating question for formId: {}, userId: {}, questionType: {}", formId, userId, dto.getQuestionType());

        var questionManager = questionManagerFactory.get(dto.getQuestionType());

        log.info("Using question manager: {} for questionType: {}", questionManager.getClass().getSimpleName(), dto.getQuestionType());

        var questionDetails = questionManager.create(formId, userId, dto);

        log.info("Created question with ID: {} for formId: {}, questionType: {}", questionDetails.getId(), formId, dto.getQuestionType());

        if (questionDetails.getQuestionType() == QuestionType.FILE_UPLOAD) {

            log.info("Updating responderNeedsToBeAuthenticated to true for formId: {} due to FILE_UPLOAD question", formId);

            formGeneralSettingsRepository.updateResponderNeedsToBeAuthenticated(formId, true);
        }

        var questionSummary = new QuestionSummaryDto(
                questionDetails.getId(),
                questionDetails.getQuestion(),
                questionDetails.getQuestionType(),
                questionDetails.getOrderIndex()
        );

        addQuestionInQuestionSummaries(formId, questionSummary);
        addQuestionInFormDetails(formId, questionDetails);
        putQuestionDetails(formId, questionDetails);
        putQuestionSummary(formId, questionSummary);

        log.info("Question creation process completed for formId: {}, questionId: {}", formId, questionDetails.getId());

        return questionDetails;
    }

    @Override
    @Transactional
    public MultipleQuestionDetailsDto updateQuestions(UUID formId, MultipleQuestionUpdateReqDto dto) {

        log.info("Updating questions for formId: {}, number of questions to update: {}", formId, dto.getQuestions().size());

        var questionDetailsList = new ArrayList<QuestionDetailsDto>();

        dto.getQuestions().forEach(question -> {

            log.info("Updating question with ID: {} for formId: {}", question.getQuestionId(), formId);

            var questionId = Long.valueOf(question.getQuestionId());

            log.info("Fetching previous question type for questionId: {}", questionId);

            var prevQType = questionRepository.findQuestionTypeById(questionId)
                    .orElseThrow(() -> new QuestionNotFoundException(questionId))
                    .getQuestionType();

            QuestionDetailsDto updatedQuestionDetails;

            if (prevQType == question.getQuestionType()) {

                log.info("Previous question type {} is same as new question type {} for questionId: {}, proceeding with update", prevQType, question.getQuestionType(), questionId);

                var manager = questionManagerFactory.get(prevQType);

                log.info("Updating question with ID: {} using manager: {}", questionId, manager.getClass().getSimpleName());

                updatedQuestionDetails = manager.update(formId, questionId, question);

                log.info("Updated question with ID: {} for formId: {}, new details: {}", questionId, formId, updatedQuestionDetails);

            } else {

                log.info("Previous question type {} is different from new question type {} for questionId: {}, proceeding with delete and create", prevQType, question.getQuestionType(), questionId);

                var prevManager = questionManagerFactory.get(prevQType);
                var newManager = questionManagerFactory.get(question.getQuestionType());

                log.info("Deleting question with ID: {} using previous manager: {}", questionId, prevManager.getClass().getSimpleName());

                prevManager.delete(questionId);

                log.info("Deleted question with ID: {}. Creating new question with type: {} using new manager: {}", questionId, question.getQuestionType(), newManager.getClass().getSimpleName());

                log.info("Creating new question for formId: {}, questionId: {}, with new question type: {}", formId, questionId, question.getQuestionType());

                updatedQuestionDetails = newManager.create(formId, questionId, question.getAddReqForQuestionTypeUpdate());

                log.info("Created new question with ID: {} for formId: {}, new question type: {}", updatedQuestionDetails.getId(), formId, updatedQuestionDetails.getQuestionType());

                redisTemplate.convertAndSend(
                        MessagingChannelNames.QUESTION_DELETED,
                        new QuestionDeleteMessage(formId, questionId, prevQType)
                );
            }

            updateQuestionInFormDetails(formId, updatedQuestionDetails);
            updateQuestionInQuestionSummaries(formId, updatedQuestionDetails);
            putQuestionDetails(formId, updatedQuestionDetails);
            putQuestionSummary(formId, new QuestionSummaryDto(
                    updatedQuestionDetails.getId(),
                    updatedQuestionDetails.getQuestion(),
                    updatedQuestionDetails.getQuestionType(),
                    updatedQuestionDetails.getOrderIndex())
            );

            questionDetailsList.add(updatedQuestionDetails);
        });

        if (dto.getQuestions()
                .stream()
                .anyMatch(q -> q.getUpdateFields().contains(QuestionUpdateReqDto.Fields.questionType))
        ) {

            log.info("One or more questions updated with questionType change for formId: {}. Updating responderNeedsToBeAuthenticated based on FILE_UPLOAD question existence.", formId);

            formGeneralSettingsRepository.updateResponderNeedsToBeAuthenticated(
                    formId,
                    questionRepository.existsByForm_IdAndQuestionType(formId, QuestionType.FILE_UPLOAD)
            );

            log.info("Updated responderNeedsToBeAuthenticated for formId: {} based on FILE_UPLOAD question existence.", formId);
        }

        log.info("Completed updating questions for formId: {}. Total questions updated: {}", formId, questionDetailsList.size());

        return new MultipleQuestionDetailsDto(questionDetailsList);
    }

    @Override
    @Transactional
    public QuestionDetailsDto copyQuestion(UUID formId, Long questionId) {

        log.info("Copying question with ID: {} for formId: {}", questionId, formId);

        log.info("Fetching parent question with ID: {} for formId: {}", questionId, formId);

        var parentQuestion = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));

        log.info("Fetched parent question with ID: {} for formId: {}, questionType: {}", questionId, formId, parentQuestion.getQuestionType());

        log.info("Creating a copy of the parent question with ID: {} for formId: {}", questionId, formId);

        var parentQuestionCopy = parentQuestion.copy();

        log.info("Created a copy of the parent question with ID: {} for formId: {}", questionId, formId);

        var repo = anyTypeQuestionRepositoryFactory.get(parentQuestion.getQuestionType());
        var manager = questionManagerFactory.get(parentQuestion.getQuestionType());

        log.info("Fetching child question with ID: {} for formId: {}", questionId, formId);

        var childQuestion = repo.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(parentQuestion.getQuestionType(), questionId));

        log.info("Fetched child question with ID: {} for formId: {}", questionId, formId);

        log.info("Creating a copy of the child question with ID: {} for formId: {}", questionId, formId);

        var childQuestionCopy = childQuestion.copy();

        log.info("Created a copy of the child question with ID: {} for formId: {}", questionId, formId);

        log.info("Updating order index of other questions in formId: {} to accommodate the copied question", formId);

        questionRepository.setQuestionOrderDuringCopyQuestion(formId, parentQuestion.getOrderIndex());

        log.info("Updated order index of other questions in formId: {} to accommodate the copied question", formId);

        parentQuestionCopy.setOrderIndex(parentQuestion.getOrderIndex() + 1);

        log.info("Saving copied parent question for formId: {}, original questionId: {}", formId, questionId);

        var savedParentQuestionCopy = questionRepository.save(parentQuestionCopy);

        log.info("Saved copied parent question with new ID: {} for formId: {}, original questionId: {}", savedParentQuestionCopy.getId(), formId, questionId);

        childQuestionCopy.setQuestion(savedParentQuestionCopy);

        log.info("Saving copied child question for formId: {}, original questionId: {}", formId, questionId);

        var savedChildQuestionCopy = repo.save(childQuestionCopy);

        log.info("Saved copied child question with new ID: {} for formId: {}, original questionId: {}", savedChildQuestionCopy.getQuestionId(), formId, questionId);

        var questionDetails = manager.toQuestionDetailsDto(savedChildQuestionCopy, savedParentQuestionCopy);

        var questionSummary = new QuestionSummaryDto(
                questionDetails.getId(),
                questionDetails.getQuestion(),
                questionDetails.getQuestionType(),
                questionDetails.getOrderIndex()
        );

        addQuestionInQuestionSummaries(formId, questionSummary);
        addQuestionInFormDetails(formId, questionDetails);
        putQuestionDetails(formId, questionDetails);
        putQuestionSummary(formId, questionSummary);

        adjustQuestionOrderIndexInCache(formId, null);

        log.info("Completed copying question for formId: {}, original questionId: {}, new copied questionId: {}", formId, questionId, questionDetails.getId());

        return questionDetails;
    }

    @Override
    @Transactional
    public SuccessMessageDto deleteQuestion(UUID formId, Long questionId) {

        log.info("Deleting question with ID: {} for formId: {}", questionId, formId);

        log.info("Fetching question summary for formId: {}, questionId: {}", formId, questionId);

        var question = questionServiceCached.getQuestionSummary(formId, questionId);

        log.info("Fetched question summary for formId: {}, questionId: {}, questionType: {}", formId, questionId, question.getQuestionType());

        log.info("Deleting question with ID: {} from the database for formId: {}", questionId, formId);

        questionRepository.deleteQuestion(questionId);

        log.info("Deleted question with ID: {} from the database for formId: {}", questionId, formId);

        log.info("Updating order index of other questions in formId: {} after deleting question with ID: {}", formId, questionId);

        questionRepository.setQuestionOrderAfterDeleteQuestion(formId, question.getOrderIndex());

        log.info("Updated order index of other questions in formId: {} after deleting question with ID: {}", formId, questionId);

        if (question.getQuestionType() == QuestionType.FILE_UPLOAD) {

            log.info("Deleted question was of type FILE_UPLOAD. Updating responderNeedsToBeAuthenticated for formId: {} based on remaining questions.", formId);

            formGeneralSettingsRepository.updateResponderNeedsToBeAuthenticated(
                    formId,
                    questionRepository.existsByForm_IdAndQuestionType(formId, QuestionType.FILE_UPLOAD)
            );

            log.info("Updated responderNeedsToBeAuthenticated for formId: {} based on remaining questions after deleting FILE_UPLOAD question.", formId);
        }

        deleteQuestionInFormDetails(formId, questionId);
        deleteQuestionInQuestionSummaries(formId, questionId);

        redisTemplate.convertAndSend(
                MessagingChannelNames.QUESTION_DELETED,
                new QuestionDeleteMessage(formId, questionId, question.getQuestionType())
        );

        log.info("Completed deletion of question with ID: {} for formId: {}", questionId, formId);

        return SuccessMessageDto.create("Question deleted successfully with question ID: " + questionId);
    }

    @Override
    @Transactional
    public SuccessMessageDto updateOrderIndex(UUID formId, Long questionId, QuestionOrderUpdateReqDto req) {

        log.info("Updating order index for questionId: {} in formId: {}. Previous index: {}, New index: {}", questionId, formId, req.getCurrentIndex(), req.getCurrentIndex());

        log.info("Fetching question with ID: {} for formId: {} to update order index", questionId, formId);

        var question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));

        log.info("Fetched question with ID: {} for formId: {}. Current order index: {}", questionId, formId, question.getOrderIndex());

        var prevIndex = question.getOrderIndex();

        if (!Objects.equals(req.getCurrentIndex(), prevIndex)) {

            log.info("Updating order index for questionId: {} in formId: {} from previous index: {} to new index: {}", questionId, formId, prevIndex, req.getCurrentIndex());

            question.setOrderIndex(req.getCurrentIndex());

            log.info("Saving updated question with ID: {} for formId: {}. New order index: {}", questionId, formId, req.getCurrentIndex());

            var updatedQuestion = questionRepository.save(question);

            log.info("Saved updated question with ID: {} for formId: {}. New order index: {}", updatedQuestion.getId(), formId, updatedQuestion.getOrderIndex());

            log.info("Updating order indexes of other questions in formId: {} to accommodate the new order index for questionId: {}", formId, questionId);

            questionRepository.updateNextQuestionOrderIndexes(formId, questionId, prevIndex, req.getCurrentIndex());

            log.info("Updated order indexes of other questions in formId: {} to accommodate the new order index for questionId: {}", formId, questionId);

            adjustQuestionOrderIndexInCache(formId, updatedQuestion);
        }

        log.info("Completed updating order index for questionId: {} in formId: {}. Previous index: {}, New index: {}", questionId, formId, prevIndex, req.getCurrentIndex());

        return SuccessMessageDto.create(
                "Question order updated successfully previous order: " + prevIndex + ". current index : " + req.getCurrentIndex()
        );
    }

    private void addQuestionInQuestionSummaries(UUID formId, QuestionSummaryDto questionSummary) {

        var cacheKey = CommonCacheNames.FORM_SERVICE_PREFIX + CommonCacheNames.SEPARATOR + QuestionCacheNames.QUESTION_SUMMARIES + CommonCacheNames.SEPARATOR + formId;

        var prevSummaries = (QuestionSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (prevSummaries != null) {
            prevSummaries.getQuestions().add(questionSummary);
            prevSummaries.getQuestions().sort(Comparator.comparingInt(QuestionSummaryDto::getOrderIndex));

            redisTemplate.opsForValue().set(cacheKey, prevSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void deleteQuestionInQuestionSummaries(UUID formId, Long questionId) {

        var cacheKey = CommonCacheNames.FORM_SERVICE_PREFIX + CommonCacheNames.SEPARATOR + QuestionCacheNames.QUESTION_SUMMARIES + CommonCacheNames.SEPARATOR + formId;

        var prevSummaries = (QuestionSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (prevSummaries != null) {

            prevSummaries.getQuestions().removeIf(q -> q.getId().equals(questionId));
            prevSummaries.getQuestions().sort(Comparator.comparingInt(QuestionSummaryDto::getOrderIndex));

            redisTemplate.opsForValue().set(cacheKey, prevSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void updateQuestionInQuestionSummaries(UUID formId, QuestionDetailsDto question) {
        var cacheKey = CommonCacheNames.FORM_SERVICE_PREFIX + CommonCacheNames.SEPARATOR + QuestionCacheNames.QUESTION_SUMMARIES + CommonCacheNames.SEPARATOR + formId;

        var prevSummaries = (QuestionSummariesDto) redisTemplate.opsForValue().get(cacheKey);

        if (prevSummaries != null) {

            prevSummaries.getQuestions().forEach(q -> {
                if (q.getId().equals(question.getId())) {
                    q.setQuestion(question.getQuestion());
                    q.setQuestionType(question.getQuestionType());
                    q.setOrderIndex(question.getOrderIndex());
                }
            });

            redisTemplate.opsForValue().set(cacheKey, prevSummaries, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void addQuestionInFormDetails(UUID formId, QuestionDetailsDto question) {
        var cacheKey = CommonCacheNames.FORM_SERVICE_PREFIX + CommonCacheNames.SEPARATOR + FormCacheNames.FORM_DETAILS + CommonCacheNames.SEPARATOR + formId;

        var formDetails = (FormDetailsDto) redisTemplate.opsForValue().get(cacheKey);

        if (formDetails != null) {

            formDetails.getQuestions().add(question);
            formDetails.getQuestions().sort(Comparator.comparingInt(QuestionDetailsDto::getOrderIndex));

            redisTemplate.opsForValue().set(cacheKey, formDetails, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void updateQuestionInFormDetails(UUID formId, QuestionDetailsDto updatedQuestion) {
        var cacheKey = CommonCacheNames.FORM_SERVICE_PREFIX + CommonCacheNames.SEPARATOR + FormCacheNames.FORM_DETAILS + CommonCacheNames.SEPARATOR + formId;

        var formDetails = (FormDetailsDto) redisTemplate.opsForValue().get(cacheKey);
        if (formDetails != null) {

            for (int i = 0; i < formDetails.getQuestions().size(); i++) {
                var q = formDetails.getQuestions().get(i);
                if (q.getId().equals(updatedQuestion.getId())) {
                    formDetails.getQuestions().set(i, updatedQuestion);
                    break;
                }
            }

            redisTemplate.opsForValue().set(cacheKey, formDetails, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void deleteQuestionInFormDetails(UUID formId, Long questionId) {
        var cacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);

        var formDetails = (FormDetailsDto) redisTemplate.opsForValue().get(cacheKey);

        if (formDetails != null) {

            formDetails.getQuestions().removeIf(q -> q.getId().equals(questionId));

            redisTemplate.opsForValue().set(cacheKey, formDetails, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }

    private void putQuestionDetails(UUID formId, QuestionDetailsDto question) {
        var cacheKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_DETAILS, "formId=" + formId, "questionId=" + question.getId());

        redisTemplate.opsForValue().set(cacheKey, question, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
    }

    private void putQuestionSummary(UUID formId, QuestionSummaryDto question) {
        var cacheKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARY, "formId=" + formId, "questionId=" + question.getId());

        redisTemplate.opsForValue().set(cacheKey, question, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
    }

    private void adjustQuestionOrderIndexInCache(UUID formId, Question updatedQuestion) {
        var formDetailsCacheKey = CacheUtil.buildKey(FormCacheNames.FORM_DETAILS, formId);
        var questionSummariesCacheKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARIES, formId);

        var formDetailsCached = (FormDetailsDto) redisTemplate.opsForValue().get(formDetailsCacheKey);
        var questionSummariesCached = (QuestionSummariesDto) redisTemplate.opsForValue().get(questionSummariesCacheKey);

        if (formDetailsCached != null || questionSummariesCached != null) {
            var idOrderIndexMap = questionRepository.findAllIdAndOrderIndexByFormId(formId)
                    .stream()
                    .collect(Collectors.toMap(
                            QuestionIdAndOrderIndexProjection::getId,
                            Function.identity()
                    ));

            if (formDetailsCached != null) {
                formDetailsCached.getQuestions().forEach(q -> {
                    var idOrderIndex = idOrderIndexMap.get(q.getId());
                    if (idOrderIndex != null) {
                        q.setOrderIndex(idOrderIndex.getOrderIndex());
                    }
                });

                formDetailsCached.getQuestions().sort(Comparator.comparingInt(QuestionDetailsDto::getOrderIndex));

                redisTemplate.opsForValue().set(formDetailsCacheKey, formDetailsCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
            }

            if (questionSummariesCached != null) {
                questionSummariesCached.getQuestions().forEach(q -> {
                    var idOrderIndex = idOrderIndexMap.get(q.getId());
                    if (idOrderIndex != null) {
                        q.setOrderIndex(idOrderIndex.getOrderIndex());
                    }
                });

                questionSummariesCached.getQuestions().sort(Comparator.comparingInt(QuestionSummaryDto::getOrderIndex));

                redisTemplate.opsForValue().set(questionSummariesCacheKey, questionSummariesCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
            }
        }

        if (updatedQuestion == null) return;

        var questionDetailsCacheKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_DETAILS, "formId=" + formId, "questionId=" + updatedQuestion.getId());

        var questionDetailsCached = (QuestionDetailsDto) redisTemplate.opsForValue().get(questionDetailsCacheKey);

        if (questionDetailsCached != null) {
            questionDetailsCached.setOrderIndex(updatedQuestion.getOrderIndex());

            redisTemplate.opsForValue().set(questionDetailsCacheKey, questionDetailsCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }

        var questionSummaryCacheKey = CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARY, "formId=" + formId, "questionId=" + updatedQuestion.getId());

        var questionSummaryCached = (QuestionSummaryDto) redisTemplate.opsForValue().get(questionSummaryCacheKey);

        if (questionSummaryCached != null) {
            questionSummaryCached.setOrderIndex(updatedQuestion.getOrderIndex());
            redisTemplate.opsForValue().set(questionSummaryCacheKey, questionSummaryCached, Duration.ofMinutes(appConfiguration.getCacheDefaultTtlMinutes()));
        }
    }


}
