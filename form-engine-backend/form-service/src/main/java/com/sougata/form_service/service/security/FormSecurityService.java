package com.sougata.form_service.service.security;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_service.feignClient.AuthServiceFeignClient;
import com.sougata.form_service.repository.formSchema.FormAccessorRepository;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.UUID;

@Component("formSecurityService")
@RequiredArgsConstructor
public class FormSecurityService {

    private final FormAccessorRepository formAccessorRepository;
    private final AuthServiceFeignClient authServiceFeignClient;
    private final FormServiceCached formServiceCached;

    public boolean canCopyForm(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canDeleteForm(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        );
    }

    public boolean canUpdateForm(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    // When editing form
    public boolean canGetForm(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    // {formId}/details endpoint
    public boolean canGetFormDetails(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canViewForm(UUID formId, UUID userId) {
        var formInfo = formServiceCached.getFormInfo(formId);

        if (formInfo.getGeneralSettings().getCanAnyoneRespond()) return true;

        if (userId == null) return false;

        return matchesEitherFormAccessorRole(
                formId,
                userId,
                FormAccessorRole.OWNER,
                FormAccessorRole.EDITOR,
                FormAccessorRole.RESPONDER
        );
    }

    public boolean canGetFormInfo(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canGetQuestionSummaries(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canAddQuestion(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canUpdateQuestion(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canCopyQuestion(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canDeleteQuestion(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canUpdateQuestionOrderIndex(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canGetFormAccessors(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER, FormAccessorRole.EDITOR
        );
    }

    public boolean canAddFormAccessors(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        );
    }

    public boolean canUpdateFormAccessor(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        );
    }

    public boolean canRemoveFormAccessor(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        );
    }

    public boolean canTransferFormOwnership(UUID formId, UUID userId) {
        return matchesEitherFormAccessorRole(
                formId, userId, FormAccessorRole.OWNER
        );
    }

    public boolean matchesEitherFormAccessorRole(UUID formId, UUID userId, FormAccessorRole... rolesToMatch) {
        var userSummary = authServiceFeignClient.getUserSummary(userId.toString(), UserIdType.ID);

        var roleOptional = formAccessorRepository.findRoleByFormIdAndUserEmailId(formId, userSummary.getEmail());

        return roleOptional.filter(formAccessorRole ->
                Arrays.stream(rolesToMatch).anyMatch(role -> role == FormAccessorRole.valueOf(formAccessorRole))
        ).isPresent();
    }

}
