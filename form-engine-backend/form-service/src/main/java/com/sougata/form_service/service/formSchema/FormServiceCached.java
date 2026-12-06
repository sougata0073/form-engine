package com.sougata.form_service.service.formSchema;

import com.sougata.form_engine.dto.form.FormDefaultSettingsDto;
import com.sougata.form_engine.dto.form.FormDetailsDto;
import com.sougata.form_engine.dto.form.FormInfoDto;

import java.util.UUID;

public interface FormServiceCached {

    FormInfoDto getFormInfo(UUID formId);

    FormDetailsDto getFormDetails(UUID formId);

    FormDefaultSettingsDto getDefaultFormSettings(UUID userId);

}
