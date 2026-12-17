package com.sougata.form_response_service.service.security;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import com.sougata.form_response_service.feignClient.FormServiceFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component("formResponseSecurityService")
@RequiredArgsConstructor
public class FormResponseSecurityService {

    private final FormServiceFeignClient formServiceFeignClient;

    public boolean canGetFormResponseCount(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetResponseSummaries(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetResponseSummary(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetFormResponseSummaries(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetIndividualFormResponse(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetIndividualFormResponseByPage(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

    public boolean canGetResponseByQuestion(UUID formId, UUID userId) {
        return formServiceFeignClient.matchesEitherFormAccessorRole(
                formId, userId, new MatchesEitherFormAccessorRoleReqDto(
                        List.of(FormAccessorRole.OWNER, FormAccessorRole.EDITOR)
                )
        ).getMatches();
    }

}
