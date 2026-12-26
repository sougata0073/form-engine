package com.sougata.form_service.feignClient;

import com.sougata.form_engine.dto.others.IsResponseSubmittedDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(value = "form-data-service", path = "api/v1")
public interface FormDataServiceFeignClient {

    @GetMapping(path = "internal/form-data/{formId}/responders/{responderId}/is-response-submitted")
    IsResponseSubmittedDto getIsResponseAlreadySubmitted(
            @PathVariable("formId") UUID formId,
            @PathVariable("responderId") String responderId
    );

}
