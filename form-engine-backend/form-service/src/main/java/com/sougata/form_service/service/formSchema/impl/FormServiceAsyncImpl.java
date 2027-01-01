package com.sougata.form_service.service.formSchema.impl;

import com.sougata.form_engine.dto.form.*;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.exception.FormDefaultSettingsNotFoundException;
import com.sougata.form_engine.exception.FormNotFoundException;
import com.sougata.form_service.model.formSchema.Form;
import com.sougata.form_service.model.formSchema.Question;
import com.sougata.form_service.repository.formSchema.AnyTypeQuestionRepositoryFactory;
import com.sougata.form_service.repository.formSchema.FormDefaultSettingsRepository;
import com.sougata.form_service.repository.formSchema.FormRepository;
import com.sougata.form_service.repository.formSchema.QuestionRepository;
import com.sougata.form_service.service.formSchema.FormServiceAsync;
import com.sougata.form_service.service.formSchema.questionManager.QuestionManagerFactory;
import com.sougata.form_service.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormServiceAsyncImpl implements FormServiceAsync {

    private final FormRepository formRepository;
    private final QuestionManagerFactory questionManagerFactory;
    private final AnyTypeQuestionRepositoryFactory anyTypeQuestionRepositoryFactory;
    private final QuestionRepository questionRepository;
    private final FormDefaultSettingsRepository formDefaultSettingsRepository;

    @Override
    public CompletableFuture<FormInfoDto> getFormInfo(UUID formId) {

        log.info("Fetching form info for formId: {}", formId);

        Form f = formRepository.findById(formId).orElseThrow(() -> new FormNotFoundException(formId));

        log.info("Fetched form info for formId: {}: {}", formId, f);

        return CompletableFuture.completedFuture(MappingUtil.toFormInfo(f));
    }

    @Override
    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public CompletableFuture<FormDetailsDto> getFormDetails(UUID formId) {

        log.info("Fetching form details for formId: {}", formId);

        var form = formRepository.findById(formId).orElseThrow(() -> new FormNotFoundException(formId));

        log.info("Fetched form details for formId: {}", formId);

        List<QuestionDetailsDto> questionDetailsList = new ArrayList<>();

        log.info("Fetching questions for formId: {}", formId);

        var questions = questionRepository.findAllByFormId(formId);

        log.info("Fetched questions for formId: {}", formId);

        var questionIdQuestionMap = questions.stream().collect(
                Collectors.toMap(
                        Question::getId,
                        Function.identity()
                )
        );

        var questionTypeMap = questions.stream().collect(Collectors.groupingBy(Question::getQuestionType));

        questionTypeMap.forEach((qType, qs) -> {
            var repo = anyTypeQuestionRepositoryFactory.get(qType);
            var manager = questionManagerFactory.get(qType);

            var qIds = qs.stream().map(Question::getId).collect(Collectors.toList());

            log.info("Fetching question details for formId: {}, questionType: {}, questionIds: {}", formId, qType, qIds);

            var qResList = repo.findAllById((Iterable<Object>) (Iterable<?>) qIds).stream()
                    .map(q -> {
                        var parentQuestion = questionIdQuestionMap.get(q.getQuestionId());
                        return manager.toQuestionDetailsDto(q, parentQuestion);
                    })
                    .toList();

            log.info("Fetched question details for formId: {}, questionType: {}, questionIds: {}", formId, qType, qIds);

            questionDetailsList.addAll(qResList);
        });

        questionDetailsList.sort(Comparator.comparingInt(QuestionDetailsDto::getOrderIndex));

        var formDetails = new FormDetailsDto(
                MappingUtil.toFormInfo(form),
                questionDetailsList
        );

        log.info("Returning form details for formId: {}", formId);

        return CompletableFuture.completedFuture(formDetails);
    }

    @Override
    public CompletableFuture<FormDefaultSettingsDto> getDefaultFormSettings(UUID userId) {

        log.info("Fetching form default settings for formId: {}", userId);

        var defSettings = formDefaultSettingsRepository.findById(userId)
                .orElseThrow(() -> new FormDefaultSettingsNotFoundException(userId));

        log.info("Fetched form default settings for formId: {}", userId);

        return CompletableFuture.completedFuture(
                new FormDefaultSettingsDto(
                        defSettings.getDefaultEmailCollectionOption(), defSettings.getMakeQuestionsRequiredByDefault()
                )
        );
    }

    @Override
    public CompletableFuture<FormSummariesDto> getRecentForms(UUID userId) {

        log.info("Fetching recent forms for formId: {}", userId);

        var forms = formRepository.findByUserIdOrderByLastOpenedOnDesc(userId)
                .stream()
                .map(f ->
                        new FormSummaryDto(f.getId(), f.getName(), f.getLastOpenedOn())
                ).toList();

        log.info("Fetched recent forms for formId: {}", userId);

        return CompletableFuture.completedFuture(new FormSummariesDto(forms));
    }
}
