package com.sougata.form_response_service.controller;

import com.sougata.form_engine.dto.form.FormResponseCountDto;
import com.sougata.form_response_service.service.FormResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1/internal/form-responses")
@RequiredArgsConstructor
public class FormResponseInternalController {

    private final FormResponseService formResponseService;

    @GetMapping(path = "{formId}/form-response-count")
    public FormResponseCountDto getFormResponseCount(
            @PathVariable("formId") UUID formId
    ) {
        return formResponseService.getFormResponseCount(formId);
    }

}
