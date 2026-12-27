package com.sougata.form_service.controller;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleResDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import com.sougata.form_service.service.formSchema.FormAccessorService;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.service.formSchema.QuestionServiceCached;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/internal/forms")
@RequiredArgsConstructor
public class FormControllerInternal {

    private final FormServiceCached formServiceCached;
    private final QuestionServiceCached questionServiceCached;
    private final FormAccessorService formAccessorService;

    @GetMapping(path = "{formId}/info")
    public FormInfoDto getFormInfo(
            @PathVariable("formId") UUID formId
    ) {
        return formServiceCached.getFormInfo(formId);
    }

    @GetMapping(path = "{formId}/details")
    public FormDetailsDto getFormDetails(
            @PathVariable("formId") UUID formId
    ) {
        return formServiceCached.getFormDetails(formId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}/summary")
    public QuestionSummaryDto getQuestionSummary(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionSummary(formId, questionId);
    }

    @GetMapping(path = "{formId}/questions/{questionId}")
    public QuestionDetailsDto getQuestionDetails(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionDetails(formId, questionId);
    }

    @PostMapping(path = "{formId}/accessors/{accessorId}/matches-either-role")
    public MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(
            @PathVariable("formId") UUID formId,
            @PathVariable("accessorId") UUID accessorId,
            @RequestBody @Valid MatchesEitherFormAccessorRoleReqDto req
    ) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId,
                accessorId,
                req.getRolesToMatch().toArray(new FormAccessorRole[0])
        );
    }

}
