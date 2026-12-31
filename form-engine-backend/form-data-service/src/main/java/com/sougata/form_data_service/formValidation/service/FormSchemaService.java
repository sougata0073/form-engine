package com.sougata.form_data_service.formValidation.service;

import com.sougata.form_data_service.formValidation.service.questionSchemaManager.QuestionSchemaManagerFactory;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.responseputrequest.QuestionResponsePutReqDto;
import com.sougata.form_engine.dto.validation.request.ResponseValidationRequestDto;
import com.sougata.form_engine.exception.FormDetailsMayChangedException;
import com.sougata.form_engine.exception.ResponseValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FormSchemaService {

    private final QuestionSchemaManagerFactory questionSchemaManagerFactory;

    public SuccessMessageDto validateResponse(UUID formId, FormDetailsDto formDetails, ResponseValidationRequestDto dto) {

        log.info("Validating responses for formId: {}", formId);

        var questionResList = formDetails.getQuestions();

        // Getting IDs of questions which are marked as required
        Set<Long> requiredQuestionIds = questionResList.stream().filter(QuestionDetailsDto::getRequired).map(QuestionDetailsDto::getId).collect(Collectors.toSet());

        // Putting question IDs of all responses into a HashSet
        Set<Long> responseQuestionIds = dto.getResponses().stream().map(QuestionResponsePutReqDto::getQuestionId).collect(Collectors.toSet());

        log.info("Required question IDs: {}", requiredQuestionIds);
        log.info("Response question IDs: {}", responseQuestionIds);

        requiredQuestionIds.forEach(qId -> {
            if (!responseQuestionIds.contains(qId)) {
                throw new FormDetailsMayChangedException();
            }
        });

        var questionDetailsMap = questionResList.stream().collect(Collectors.toMap(QuestionDetailsDto::getId, Function.identity()));

        // Now passing each response into validators
        dto.getResponses().forEach(vReq -> {
            var questionManager = questionSchemaManagerFactory.get(vReq.getQuestionType());
            var questionDetails = questionDetailsMap.get(vReq.getQuestionId());

            if (questionDetails == null) {
                throw new FormDetailsMayChangedException();
            }

            log.info("Validating response for questionId: {}", vReq.getQuestionId());

            boolean isValid = questionManager.validateResponse(vReq, questionDetailsMap.get(vReq.getQuestionId()));

            log.info("Validation result for questionId: {}: {}", vReq.getQuestionId(), isValid);

            if (!isValid) {
                throw new ResponseValidationException(
                        String.format("Response is invalid. Question type: %s", vReq.getQuestionType())
                );
            }
        });

        log.info("All responses are valid for formId: {}", formId);

        return SuccessMessageDto.create("All responses are valid");
    }


}
