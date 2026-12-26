package com.sougata.form_data_service.controller;

import com.sougata.form_data_service.service.FormDataService;
import com.sougata.form_engine.dto.others.IsResponseSubmittedDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/internal/form-data")
@RequiredArgsConstructor
public class FormDataInternalController {

    private final FormDataService formDataService;

    @GetMapping(path = "{formId}/responders/{responderId}/is-response-submitted")
    public IsResponseSubmittedDto getIsResponseAlreadySubmitted(
            @PathVariable("formId") UUID formId,
            @PathVariable("responderId") String responderId
    ) {
        return formDataService.getIsResponseAlreadySubmitted(formId, responderId);
    }

}
