package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.common.PatchReqDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldNameConstants
public class FormAccessorUpdateReqDto extends PatchReqDto {
    @NotNull
    private FormAccessorRole accessorRole;
}
