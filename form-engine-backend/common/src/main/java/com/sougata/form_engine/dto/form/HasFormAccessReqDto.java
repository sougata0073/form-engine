package com.sougata.form_engine.dto.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sougata.form_engine.constant.FormAccessorRole;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HasFormAccessReqDto {

    private String userEmailId;

    @NotNull
    private FormAccessorRole needAccessFor;

    @AssertTrue
    @JsonIgnore
    public boolean cannotAskFormOwnerAccess() {
        return needAccessFor != FormAccessorRole.OWNER;
    }
}
