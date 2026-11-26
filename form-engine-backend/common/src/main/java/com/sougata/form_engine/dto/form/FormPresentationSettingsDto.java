package com.sougata.form_engine.dto.form;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormPresentationSettingsDto {
    private Boolean showProgressBar;
    private Boolean shuffleQuestionOrder;
    private String responseSavedConfirmationMessage;
    private Boolean showLinkToSubmitAnotherResponse;
    private Boolean shareResponseSummaryWithResponders;
    private Boolean disableAutoSaveForAllRespondents;

    public boolean isFormPresentationSettingsChanged(FormPresentationSettingsDto o) {
        return !Objects.equals(shuffleQuestionOrder, o.shuffleQuestionOrder);
    }
}
