package com.sougata.form_service.service.security;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_service.service.formSchema.FormAccessorService;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("formSecurityService")
@RequiredArgsConstructor
public class FormSecurityService {

    private final FormServiceCached formServiceCached;
    private final FormAccessorService formAccessorService;

    public boolean canCopyForm(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canDeleteForm(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        ).getMatches();
    }

    public boolean canUpdateForm(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    // When editing form
    public boolean canGetForm(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    // {formId}/details endpoint
    public boolean canGetFormDetails(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canViewForm(UUID formId, UUID userId) {
        var formInfo = formServiceCached.getFormInfo(formId);

        if (formInfo.getGeneralSettings().getCanAnyoneRespond()) return true;

        if (userId == null) return false;

        return formAccessorService.matchesEitherFormAccessorRole(
                formId,
                userId,
                FormAccessorRole.OWNER,
                FormAccessorRole.EDITOR,
                FormAccessorRole.RESPONDER
        ).getMatches();
    }

    public boolean canGetFormInfo(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canGetQuestionSummaries(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canAddQuestion(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canUpdateQuestion(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canCopyQuestion(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canDeleteQuestion(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canUpdateQuestionOrderIndex(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canGetFormAccessors(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        ).getMatches();
    }

    public boolean canAddFormAccessors(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        ).getMatches();
    }

    public boolean canUpdateFormAccessor(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        ).getMatches();
    }

    public boolean canRemoveFormAccessor(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        ).getMatches();
    }

    public boolean canTransferFormOwnership(UUID formId, UUID userId) {
        return formAccessorService.matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        ).getMatches();
    }

}
