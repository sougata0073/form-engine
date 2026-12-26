package com.sougata.form_data_service.service.security;

import com.sougata.form_data_service.feignClient.FormServiceFeignClient;
import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component("formDataSecurityService")
@RequiredArgsConstructor
public class FormDataSecurityService {

    private final FormServiceFeignClient formServiceFeignClient;

    public boolean canSaveResponse(UUID formId, UUID responderId) {
        var formInfo = formServiceFeignClient.getFormInfoInternal(formId);

        if (formInfo.getGeneralSettings().getCanAnyoneRespond()) return true;

        if (formInfo.getGeneralSettings().getResponderNeedsToBeAuthenticated() && responderId == null) return false;

        if (!formInfo.getGeneralSettings().getResponderNeedsToBeAuthenticated()) return true;

        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId,
                responderId,
                new MatchesEitherFormAccessorRoleReqDto(
                        List.of(
                                FormAccessorRole.OWNER,
                                FormAccessorRole.EDITOR,
                                FormAccessorRole.RESPONDER
                        )
                )
        ).getMatches();
    }

    public boolean canGetFormResponse(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId,
                userId,
                new MatchesEitherFormAccessorRoleReqDto(
                        List.of(
                                FormAccessorRole.OWNER,
                                FormAccessorRole.EDITOR
                        )
                )
        ).getMatches();
    }

    public boolean canDeleteFormResponse(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId,
                userId,
                new MatchesEitherFormAccessorRoleReqDto(
                        List.of(
                                FormAccessorRole.OWNER,
                                FormAccessorRole.EDITOR
                        )
                )
        ).getMatches();
    }
}
