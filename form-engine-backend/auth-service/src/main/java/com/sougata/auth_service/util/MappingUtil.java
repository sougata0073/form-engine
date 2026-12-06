package com.sougata.auth_service.util;

import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.form_engine.projection.UserProjection;

public final class MappingUtil {

    public static UserSummaryDto userProjectionToSummaryDto(UserProjection proj) {
        var userSummary = new UserSummaryDto();

        userSummary.setUserId(proj.getId());
        userSummary.setEmail(proj.getEmail());
        userSummary.setUserName(proj.getUserName());
        userSummary.setGoogleId(proj.getGoogleId());
        userSummary.setAvatarUrl(proj.getAvatarUrl());

        return userSummary;
    }

}
