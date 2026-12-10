package com.sougata.form_engine.dto.messaging;

import com.sougata.form_engine.dto.user.UserSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserCreatedMessage {
    private UserSummaryDto user;
}
