package com.sougata.form_service.feignClient;

import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.dto.user.UserSummariesDto;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "auth-service", path = "api/v1")
public interface AuthServiceFeignClient {

    @GetMapping(path = "users/{id}/summary")
    UserSummaryDto getUserSummary(
            @PathVariable("id") String id,
            @RequestParam("userIdType") UserIdType userIdType
    );

    @PostMapping(path = "users/summaries")
    UserSummariesDto getUserSummaries(
            @RequestBody List<String> ids,
            @RequestParam("userIdType") UserIdType userIdType
    );

}
