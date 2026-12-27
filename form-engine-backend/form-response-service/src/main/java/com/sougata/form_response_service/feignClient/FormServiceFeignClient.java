package com.sougata.form_response_service.feignClient;

import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleResDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(value = "form-service", path = "api/v1")
public interface FormServiceFeignClient {

    @GetMapping(path = "forms/{formId}/details")
    FormDetailsDto getFormDetails(@PathVariable("formId") UUID formId);

    @GetMapping(path = "internal/forms/{formId}/questions/{questionId}/summary")
    QuestionSummaryDto getQuestionSummaryInternal(@PathVariable("formId") UUID formId, @PathVariable("questionId") Long questionId);

    @GetMapping(path = "internal/forms/{formId}/questions/{questionId}")
    QuestionDetailsDto getQuestionDetailsInternal(@PathVariable("formId") UUID formId, @PathVariable("questionId") Long questionId);

    @PostMapping(path = "internal/forms/{formId}/accessors/{accessorId}/matches-either-role")
    MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(
            @PathVariable("formId") UUID formId,
            @PathVariable("accessorId") UUID accessorId,
            @RequestBody MatchesEitherFormAccessorRoleReqDto req
    );

}
