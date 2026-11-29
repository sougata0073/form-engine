package com.sougata.form_engine.dto.user;

import com.sougata.form_engine.constant.FormAccessorRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormAccessorDto extends UserSummaryDto {
    private FormAccessorRole role;
}
