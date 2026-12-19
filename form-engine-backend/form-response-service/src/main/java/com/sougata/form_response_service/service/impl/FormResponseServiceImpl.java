package com.sougata.form_response_service.service.impl;

import com.sougata.form_engine.constant.DistributedLockNames;
import com.sougata.form_engine.constant.cache.FormResponseCacheNames;
import com.sougata.form_engine.dto.form.FormResponseCountDto;
import com.sougata.form_engine.dto.form.FormResponseSummariesDto;
import com.sougata.form_engine.dto.formResponse.individual.FormResponseIndividualDto;
import com.sougata.form_engine.dto.formResponse.question.ResponseByQuestionResponse;
import com.sougata.form_engine.dto.formResponse.question.ResponseQuestionDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryDto;
import com.sougata.form_engine.dto.formResponse.summary.ResponseSummaryResDto;
import com.sougata.form_response_service.service.CommonService;
import com.sougata.form_response_service.service.FormResponseService;
import com.sougata.form_response_service.service.FormResponseServiceAsync;
import com.sougata.form_response_service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormResponseServiceImpl implements FormResponseService {

    private final CommonService commonService;
    private final FormResponseServiceAsync formResponseServiceAsync;

    @Override
    public ResponseSummaryResDto getResponseSummaries(UUID formId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.responseSummariesDbLoad(formId),
                CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_SUMMARIES, formId),
                () -> formResponseServiceAsync.getResponseSummaries(formId)
        );
    }

    @Override
    public ResponseSummaryDto<?> getResponseSummary(UUID formId, Long questionId, Pageable pageable) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.responseSummaryDbLoad(formId, questionId, pageable),
                CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_SUMMARY, "formId=" + formId, "questionId=" + questionId, "pageNumber=" + pageable.getPageNumber(), "pageSize=" + pageable.getPageSize()),
                () -> formResponseServiceAsync.getResponseSummary(formId, questionId, pageable)
        );
    }

    @Override
    public FormResponseSummariesDto getFormResponseSummaries(UUID formId, Long questionId, String formResponsesIdentifier, Pageable pageable) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.formResponseSummariesDbLoad(formId, questionId, formResponsesIdentifier, pageable),
                CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_SUMMARIES, "formId=" + formId, "questionId=" + questionId, "formResponseIdentifier=" + formResponsesIdentifier, "pageNumber=" + pageable.getPageNumber(), "pageSize=" + pageable.getPageSize()),
                () -> formResponseServiceAsync.getFormResponseSummaries(formId, questionId, formResponsesIdentifier, pageable)
        );
    }

    @Override
    public FormResponseIndividualDto getIndividualFormResponse(UUID formId, UUID formResponseId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.individualFormResponseDbLoad(formId, formResponseId),
                CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE, "formId=" + formId, "formResponseId=" + formResponseId),
                () -> formResponseServiceAsync.getIndividualFormResponse(formId, formResponseId)
        );
    }

    @Override
    public FormResponseIndividualDto getIndividualFormResponseByPage(UUID formId, Long page) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.individualFormResponseByPageDbLoad(formId, page),
                CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_BY_PAGE, "formId=" + formId, "page=" + page),
                () -> formResponseServiceAsync.getIndividualFormResponseByPage(formId, page)
        );
    }

    @Override
    public ResponseQuestionDto<? extends ResponseByQuestionResponse> getResponseByQuestion(UUID formId, Long questionId, Map<String, String> extraParams, Pageable pageable) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.responseByQuestionDbLoad(formId, questionId, extraParams),
                CacheUtil.buildKey(FormResponseCacheNames.RESPONSE_BY_QUESTION, "formId=" + formId, "questionId=" + questionId, "extraParams=" + extraParams.entrySet()),
                () -> formResponseServiceAsync.getResponseByQuestion(formId, questionId, extraParams, pageable)
        );
    }

    @Override
    public FormResponseCountDto getFormResponseCount(UUID formId) {
        return commonService.cacheInFlightWrapper(
                DistributedLockNames.formResponseCountDbLoad(formId),
                CacheUtil.buildKey(FormResponseCacheNames.FORM_RESPONSE_COUNT, formId),
                () -> formResponseServiceAsync.getFormResponseCount(formId)
        );
    }

}
