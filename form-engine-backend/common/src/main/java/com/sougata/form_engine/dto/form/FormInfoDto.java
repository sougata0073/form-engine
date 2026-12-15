package com.sougata.form_engine.dto.form;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormInfoDto {
    private UUID id;
    private String name;
    private String title;
    private String description;
    private UUID userId;
    private Instant lastOpenedOn;
    private FormGeneralSettingsDto generalSettings;
    private FormPresentationSettingsDto presentationSettings;
    private FormQuizSettingsDto quizSettings;
    private FormResponseSettingsDto responseSettings;

    public boolean isFormInfoChanged(FormInfoDto o) {
        if (!Objects.equals(id, o.id) || !Objects.equals(name, o.name)
                || !Objects.equals(title, o.title) || !Objects.equals(description, o.description)
        ) {
            return true;
        }

        return generalSettings.isFormGeneralSettingsChanged(o.generalSettings)
                || presentationSettings.isFormPresentationSettingsChanged(o.presentationSettings)
                || quizSettings.isFormQuizSettingChanged(o.quizSettings)
                || responseSettings.isFormResponseSettingsChanged(o.responseSettings);
    }

}
