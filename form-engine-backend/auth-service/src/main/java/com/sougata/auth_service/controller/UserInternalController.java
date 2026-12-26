package com.sougata.auth_service.controller;

import com.sougata.auth_service.service.UserService;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/internal/users")
public class UserInternalController {

    private final UserService userService;

    @GetMapping(path = "{id}/summary")
    public UserSummaryDto getUserSummary(
            @PathVariable("id") String userId,
            @RequestParam("userIdType") UserIdType userIdType
    ) {
        return userService.getUserSummary(userId, userIdType);
    }
}
