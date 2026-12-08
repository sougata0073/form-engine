package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormOwnershipFailureReason;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormOwnershipTransferResDto {
    private Boolean isSuccessful;
    private FormOwnershipFailureReason failureReason;
}
