package com.sougata.form_response_service.controller;

import com.sougata.form_response_service.service.streaming.FormResponseSseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/streams/form-responses")
@RequiredArgsConstructor
public class FormResponseSseController {

    private final FormResponseSseService formResponseSseService;

    @GetMapping(path = "change/{formId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeFormResponseChange(
            @PathVariable("formId") UUID formId
    ) {
        return formResponseSseService.onFormResponseChangeSubscribe(formId);
    }

}
