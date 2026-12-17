package com.sougata.form_response_service.feignClient;

import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleResDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(value = "form-service", path = "api/v1/forms")
public interface FormServiceFeignClient {

    @GetMapping(path = "{formId}/details")
    FormDetailsDto getFormDetails(@PathVariable("formId") UUID formId);

    @GetMapping(path = "{formId}/questions/{questionId}/summary")
    QuestionSummaryDto getQuestionSummary(@PathVariable("formId") UUID formId, @PathVariable("questionId") Long questionId);

    @GetMapping(path = "{formId}/questions/{questionId}")
    QuestionDetailsDto getQuestionDetails(@PathVariable("formId") UUID formId, @PathVariable("questionId") Long questionId);

    @PostMapping(path = "{formId}/accessors/{accessorId}/matches-either-role")
    MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(
            @PathVariable("formId") UUID formId,
            @PathVariable("accessorId") UUID accessorId,
            @RequestBody @Valid MatchesEitherFormAccessorRoleReqDto req
    );

}
