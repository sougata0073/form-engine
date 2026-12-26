package com.sougata.form_data_service.feignClient;

import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(value = "auth-service", path = "api/v1")
public interface AuthServiceFeignClient {

    @GetMapping(path = "internal/users/{id}/summary")
    UserSummaryDto getUserSummaryInternal(
            @PathVariable("id") UUID id,
            @RequestParam("userIdType") UserIdType userIdType
    );

}
