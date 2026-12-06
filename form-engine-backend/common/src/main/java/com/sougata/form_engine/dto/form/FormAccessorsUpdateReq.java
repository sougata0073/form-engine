package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormAccessorRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormAccessorsUpdateReq {

    @NotNull
    private Boolean notifyPeople;

    private String notifyPeopleMessage;

    @NotNull
    private List<@NotNull @Valid FormAccessorUpdateReq> accessors;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FormAccessorUpdateReq {
        @NotNull
        @Email
        private String email;

        @NotNull
        private FormAccessorRole role;
    }

}
