package com.sougata.form_service.controller;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.constant.HttpHeaderConstant;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_engine.constant.cache.QuestionCacheNames;
import com.sougata.form_engine.dto.form.*;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import com.sougata.form_engine.dto.question.details.MultipleQuestionDetailsDto;
import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import com.sougata.form_engine.dto.question.schemaaddrequest.QuestionAddReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.MultipleQuestionUpdateReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.QuestionOrderUpdateReqDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummariesDto;
import com.sougata.form_engine.dto.question.summary.QuestionSummaryDto;
import com.sougata.form_service.service.formSchema.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/forms")
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;
    private final FormServiceCached formServiceCached;
    private final QuestionService questionService;
    private final QuestionServiceCached questionServiceCached;
    private final FormAccessorService formAccessorService;

    @PostMapping
    public ResponseEntity<FormInfoDto> addForm(
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        var res = formService.createForm(userId);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PostMapping(path = "{formId}/copy")
    @PreAuthorize("@formSecurityService.canCopyForm(#formId, #userId)")
    public ResponseEntity<FormInfoDto> copyForm(
            @Valid @RequestBody CopyFormReqDto req,
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        var res = formService.copyForm(formId, req, userId);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @DeleteMapping(path = "{formId}")
    @CacheEvict(cacheNames = {FormCacheNames.FORM_DETAILS, FormCacheNames.FORM_INFO}, key = "#formId")
    @PreAuthorize("@formSecurityService.canDeleteForm(#formId, #userId)")
    public SuccessMessageDto deleteForm(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formService.deleteForm(formId, userId);
    }

    @PatchMapping(path = "{formId}")
    @PreAuthorize("@formSecurityService.canUpdateForm(#formId, #userId)")
    public FormInfoDto updateForm(
            @PathVariable("formId") UUID formId,
            @Valid @RequestBody FormUpdateReqDto dto,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formService.updateForm(formId, dto, userId);
    }

    @GetMapping(path = "{formId}")
    @PreAuthorize("@formSecurityService.canGetForm(#formId, #userId)")
    public FormDetailsDto getForm(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formService.getForm(formId, userId);
    }

    @GetMapping(path = "{formId}/details")
    @PreAuthorize("@formSecurityService.canGetFormDetails(#formId, #userId)")
    public FormDetailsDto getFormDetails(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formServiceCached.getFormDetails(formId);
    }

    @GetMapping(path = "{formId}/view")
    @PreAuthorize("@formSecurityService.canViewForm(#formId, #userId)")
    public FormDetailsDto viewForm(
            @PathVariable("formId") UUID formId,
            @RequestHeader(value = HttpHeaderConstant.X_USER_ID, required = false) UUID userId,
            @RequestHeader(HttpHeaderConstant.X_FORWARDED_FOR) String clientIps
    ) {
        return formService.viewForm(formId, userId, clientIps);
    }

    @GetMapping(path = "{formId}/info")
    @PreAuthorize("@formSecurityService.canGetFormInfo(#formId, #userId)")
    public FormInfoDto getFormInfo(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formServiceCached.getFormInfo(formId);
    }

    @GetMapping(path = "{formId}/question-summaries")
    @PreAuthorize("@formSecurityService.canGetQuestionSummaries(#formId, #userId)")
    public QuestionSummariesDto getQuestionSummaries(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return questionServiceCached.getQuestionSummaries(formId);
    }

    // Only accessed by internal services
    @GetMapping(path = "{formId}/questions/{questionId}/summary")
    public QuestionSummaryDto getQuestionSummary(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionSummary(formId, questionId);
    }

    // Only accessed by internal services
    @GetMapping(path = "{formId}/questions/{questionId}")
    public QuestionDetailsDto getQuestionDetails(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId
    ) {
        return questionServiceCached.getQuestionDetails(formId, questionId);
    }

    @PostMapping(path = "{formId}/questions")
    @PreAuthorize("@formSecurityService.addQuestion(#formId, #userId)")
    public ResponseEntity<QuestionDetailsDto> addQuestion(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            @Valid @RequestBody QuestionAddReqDto body
    ) {
        var res = questionService.createQuestion(formId, userId, body);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PatchMapping(path = "{formId}/questions")
    @PreAuthorize("@formSecurityService.updateQuestion(#formId, #userId)")
    public MultipleQuestionDetailsDto updateQuestion(
            @PathVariable("formId") UUID formId,
            @Valid @RequestBody MultipleQuestionUpdateReqDto body,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return questionService.updateQuestions(formId, body);
    }

    @PostMapping(path = "{formId}/questions/{questionId}/copy")
    @PreAuthorize("@formSecurityService.copyQuestion(#formId, #userId)")
    public QuestionDetailsDto copyQuestion(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return questionService.copyQuestion(formId, questionId);
    }

    @DeleteMapping(path = "{formId}/questions/{questionId}")
    @CacheEvict(
            cacheNames = {QuestionCacheNames.QUESTION_DETAILS, QuestionCacheNames.QUESTION_SUMMARY},
            key = "'formId=' + #formId + '::questionId=' + #questionId"
    )
    @PreAuthorize("@formSecurityService.deleteQuestion(#formId, #userId)")
    public SuccessMessageDto deleteQuestion(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return questionService.deleteQuestion(formId, questionId);
    }

    @PatchMapping(path = "{formId}/questions/{questionId}/order")
    @PreAuthorize("@formSecurityService.canUpdateQuestionOrderIndex(#formId, #userId)")
    public SuccessMessageDto updateQuestionIndex(
            @PathVariable("formId") UUID formId,
            @PathVariable("questionId") Long questionId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            @RequestBody @Valid QuestionOrderUpdateReqDto req
    ) {
        return questionService.updateOrderIndex(formId, questionId, req);
    }

    @GetMapping(path = "recent")
    @Cacheable(cacheNames = {FormCacheNames.RECENT_FORMS}, key = "#userId")
    public FormSummariesDto getRecentForms(
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formService.getRecentForms(userId);
    }

    @GetMapping(path = "default-settings")
    public FormDefaultSettingsDto getFormDefaultSettings(
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId
    ) {
        return formServiceCached.getDefaultFormSettings(userId);
    }

    @PatchMapping(path = "default-settings")
    @CachePut(cacheNames = {FormCacheNames.FORM_DEFAULT_SETTINGS}, key = "#userId")
    public FormDefaultSettingsDto updateFormDefaultSettings(
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            @RequestBody @Valid FormDefaultSettingsUpdateReqDto req
    ) {
        return formService.updateDefaultFormSettings(userId, req);
    }

    @GetMapping(path = "{formId}/accessors")
    @Cacheable(
            cacheNames = {FormCacheNames.FORM_ACCESSORS},
            key = "'formId=' + #formId + '::pageNumber=' + #pageable.pageNumber + '::pageSize=' + #pageable.pageSize"
    )
    @PreAuthorize("@formSecurityService.canGetFormAccessors(#formId, #userId)")
    public FormAccessorsDto getFormAccessors(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            Pageable pageable
    ) {
        return formAccessorService.getFormAccessors(formId, pageable);
    }

    @PostMapping(path = "{formId}/accessors")
    @CacheEvict(cacheNames = {FormCacheNames.FORM_ACCESSORS}, allEntries = true)
    @PreAuthorize("@formSecurityService.canAddFormAccessors(#formId, #userId)")
    public SuccessMessageDto addFormAccessors(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            @RequestBody @Valid FormAccessorsUpdateReq req
    ) {
        return formAccessorService.addFormAccessors(formId, req);
    }

    @PatchMapping(path = "{formId}/accessors/{accessorEmailId}")
    @CacheEvict(cacheNames = {FormCacheNames.FORM_ACCESSORS}, allEntries = true)
    @PreAuthorize("@formSecurityService.canUpdateFormAccessor(#formId, #formOwnerId)")
    public SuccessMessageDto updateFormAccessor(
            @PathVariable("formId") UUID formId,
            @PathVariable("accessorEmailId") String accessorEmailId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID formOwnerId,
            @RequestBody @Valid FormAccessorUpdateReqDto updateReq
    ) {
        return formAccessorService.updateFormAccessor(formId, formOwnerId, accessorEmailId, updateReq);
    }

    @PostMapping(path = "{formId}/delete-accessors")
    @CacheEvict(cacheNames = {FormCacheNames.FORM_ACCESSORS}, allEntries = true)
    @PreAuthorize("@formSecurityService.canRemoveFormAccessor(#formId, #userId)")
    public SuccessMessageDto removeFormAccessors(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID userId,
            @RequestBody @Valid FormAccessorsDeleteReq req
    ) {
        return formAccessorService.removeFormAccessors(formId, req);
    }

    @PostMapping(path = "{formId}/transfer-ownership")
    @PreAuthorize("@formSecurityService.canTransferFormOwnership(#formId, #prevOwnerId)")
    public FormOwnershipTransferResDto transferFormOwnership(
            @PathVariable("formId") UUID formId,
            @RequestHeader(HttpHeaderConstant.X_USER_ID) UUID prevOwnerId,
            @RequestBody @Valid FormOwnershipTransferReqDto req
    ) {
        return formAccessorService.transferFormOwnership(formId, prevOwnerId, req);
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
