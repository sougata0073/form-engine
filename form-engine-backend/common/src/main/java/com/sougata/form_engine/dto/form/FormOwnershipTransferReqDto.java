package com.sougata.form_engine.dto.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormOwnershipTransferReqDto {

    @NotNull
    @Email
    private String newOwnerEmail;

}
