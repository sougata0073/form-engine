package com.sougata.form_engine.dto.form;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormGeneralSettingsDto {
    private Boolean published;
    private Boolean acceptingResponse;
    private Boolean canAnyoneEdit;
    private Boolean canAnyoneRespond;
    private String notAcceptingResponseMessage;
    private Instant stopAcceptingResponseOn;
    private Integer responseLimit;
    private Boolean responderNeedsToBeAuthenticated;

    public boolean isFormGeneralSettingsChanged(FormGeneralSettingsDto o) {
        return false;
    }

}
