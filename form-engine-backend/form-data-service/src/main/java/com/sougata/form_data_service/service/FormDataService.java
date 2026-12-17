package com.sougata.form_data_service.service;

import com.sougata.form_engine.dto.form.FormResponsePutReqDto;
import com.sougata.form_engine.dto.form.FormResponsePutResDto;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDtoNoPage;
import com.sougata.form_engine.dto.others.IsResponseSubmittedDto;
import com.sougata.form_engine.dto.others.SuccessMessageDto;

import java.util.UUID;

public interface FormDataService {

    FormResponsePutResDto saveFormResponse(UUID formId, FormResponsePutReqDto req, UUID responderId, String clientIps);

    SuccessMessageDto deleteFormResponse(UUID formId, UUID formResponseId);

    FormResponseIndividualDtoNoPage getFormResponse(UUID formId, UUID formResponseId);

    IsResponseSubmittedDto getIsResponseAlreadySubmitted(UUID formId, String responderId);
}
