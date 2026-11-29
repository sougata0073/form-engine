package com.sougata.form_service.feignClient;

import com.sougata.form_engine.dto.user.UserSummariesDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@FeignClient(value = "auth-service", path = "api/v1/users")
public interface AuthServiceFeignClient {

    @PostMapping(path = "summaries")
    UserSummariesDto getUserSummaries(@RequestBody List<UUID> userIds);

}
