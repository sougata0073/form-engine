package com.sougata.form_engine.projection;

import java.util.UUID;

public interface UserProjection {
    UUID getId();

    String getGoogleId();

    String getUserName();

    String getEmail();

    Boolean getIsEmailVerified();

    String getAvatarUrl();
}
