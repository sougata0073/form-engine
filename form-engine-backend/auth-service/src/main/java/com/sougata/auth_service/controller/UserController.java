package com.sougata.auth_service.controller;

import com.sougata.auth_service.service.UserService;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.dto.user.UserSummariesDto;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/users")
public class UserController {

    private final UserService userService;

    @GetMapping(path = "{id}/summary")
    public UserSummaryDto getUserSummary(
            @PathVariable("id") String userId,
            @RequestParam("userIdType") UserIdType userIdType
    ) {
        return userService.getUserSummary(userId, userIdType);
    }

    @PostMapping(path = "summaries")
    public UserSummariesDto getUserSummaries(
            @RequestBody List<String> ids,
            @RequestParam("userIdType") UserIdType userIdType
    ) {
        return userService.getUserSummaries(ids, userIdType);
    }
}
