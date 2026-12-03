package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.user.UserSummaryDto;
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
