package com.sougata.form_engine.dto.user;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserSummaryDto {
    private UUID userId;
    private String userName;
    private String email;
    private String googleId;
    private String avatarUrl;
}
