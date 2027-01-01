package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.QuestionCacheNames;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummariesDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import com.sougata.form_engine.exception.QuestionNotFoundException;
import com.sougata.form_service.projection.QuestionSummaryProjection;
import com.sougata.form_service.repository.formSchema.QuestionRepository;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.formSchema.QuestionServiceCached;
import com.sougata.form_service.service.formSchema.questionManager.QuestionManagerFactory;
import com.sougata.form_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionServiceCachedImpl implements QuestionServiceCached {

    private final QuestionManagerFactory questionManagerFactory;
    private final QuestionRepository questionRepository;
    private final CommonService commonService;

    @Override
    public QuestionDetailsDto getQuestionDetails(UUID formId, Long questionId) {

        Supplier<CompletableFuture<QuestionDetailsDto>> dbLoaderFn = new Supplier<>() {

            @Override
            @Transactional(readOnly = true)
            public CompletableFuture<QuestionDetailsDto> get() {
                var qType = questionRepository.findQuestionTypeById(questionId)
                        .orElseThrow(() -> new QuestionNotFoundException(questionId))
                        .getQuestionType();

                var manager = questionManagerFactory.get(qType);

                log.info("Fetching question details for formId: {}, questionId: {}, questionType: {}", formId, questionId, qType);

                var questionDetails = manager.get(formId, questionId);

                log.info("Fetched question details for formId: {}, questionId: {}, questionType: {}, questionDetails: {}", formId, questionId, qType, questionDetails);

                return CompletableFuture.completedFuture(questionDetails);
            }

        };

        return commonService.cacheInFlightWrapper(
                DistributedLockNames.questionDetailsDbLoad(formId, questionId),
                CacheUtil.buildKey(QuestionCacheNames.QUESTION_DETAILS, "formId=" + formId, "questionId" + questionId),
                dbLoaderFn
        );
    }

    @Override
    public QuestionSummariesDto getQuestionSummaries(UUID formId) {

        Supplier<CompletableFuture<QuestionSummariesDto>> dbLoaderFn = () -> {

            log.info("Fetching question summaries for formId: {}", formId);

            var questionProjections = new ArrayList<>(
                    questionRepository.findQuestionSummariesByFormId(formId)
            );

            log.info("Fetched {} question summaries for formId: {}", questionProjections.size(), formId);

            questionProjections.sort(Comparator.comparingInt(QuestionSummaryProjection::getOrderIndex));

            var questions = questionProjections
                    .stream()
                    .map(q ->
                            new QuestionSummaryDto(q.getId(), q.getQuestion(), q.getQuestionType(), q.getOrderIndex())
                    ).toList();

            log.info("Returning question summaries for formId: {}, questionSummaries: {}", formId, questions);

            return CompletableFuture.completedFuture(new QuestionSummariesDto(questions));
        };

        return commonService.cacheInFlightWrapper(
                DistributedLockNames.questionSummariesDbLoad(formId),
                CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARIES, formId),
                dbLoaderFn
        );
    }

    @Override
    public QuestionSummaryDto getQuestionSummary(UUID formId, Long questionId) {

        Supplier<CompletableFuture<QuestionSummaryDto>> dbLoaderFn = new Supplier<>() {
            @Override
            @Transactional(readOnly = true)
            public CompletableFuture<QuestionSummaryDto> get() {

                log.info("Fetching question summary for formId: {}, questionId: {}", formId, questionId);

                var q = questionRepository.findQuestionSummaryById(questionId)
                        .orElseThrow(() -> new QuestionNotFoundException(questionId));

                log.info("Fetched question summary for formId: {}, questionId: {}, questionSummary: {}", formId, questionId, q);

                return CompletableFuture.completedFuture(
                        new QuestionSummaryDto(q.getId(), q.getQuestion(), q.getQuestionType(), q.getOrderIndex())
                );
            }
        };

        return commonService.cacheInFlightWrapper(
                DistributedLockNames.questionSummaryDbLoad(formId, questionId),
                CacheUtil.buildKey(QuestionCacheNames.QUESTION_SUMMARY, "formId=" + formId, "questionId" + questionId),
                dbLoaderFn
        );
    }

}
