package com.sougata.form_data_service.feignClient;

import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleReqDto;
import com.sougata.form_engine.dto.form.MatchesEitherFormAccessorRoleResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(value = "form-service", path = "api/v1")
public interface FormServiceFeignClient {

    @GetMapping(path = "internal/forms/{formId}/info")
    FormInfoDto getFormInfoInternal(@PathVariable("formId") UUID formId);

    @PostMapping(path = "internal/forms/{formId}/accessors/{accessorId}/matches-either-role")
    MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(
            @PathVariable("formId") UUID formId,
            @PathVariable("accessorId") UUID accessorId,
            @RequestBody MatchesEitherFormAccessorRoleReqDto req
    );

    @GetMapping(path = "internal/forms/{formId}/details")
    FormDetailsDto getFormDetailsInternal(@PathVariable("formId") UUID formId);
}
