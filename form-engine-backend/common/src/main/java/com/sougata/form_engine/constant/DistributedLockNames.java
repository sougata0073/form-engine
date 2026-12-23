package com.sougata.form_engine.constant;

import com.sougata.form_engine.constant.cache.CommonCacheNames;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public final class DistributedLockNames {

    public static String formMultipleResponse(UUID formId, String responderId) {
        return "formMultipleResponseLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + responderId;
    }

    public static String formDetailsDbLoad(UUID formId) {
        return "formDetailsDbLoadLock" + CommonCacheNames.SEPARATOR + formId;
    }

    public static String formDefaultSettingsSave(UUID userId) {
        return "formDefaultSettingsSaveLock" + CommonCacheNames.SEPARATOR + userId;
    }

    public static String responseSummariesDbLoad(UUID formId) {
        return "responseSummariesDbLoadLock" + CommonCacheNames.SEPARATOR + formId;
    }

    public static String responseSummaryDbLoad(UUID formId, Long questionId, Pageable pageable) {
        return "responseSummaryDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + questionId + CommonCacheNames.SEPARATOR + pageable.getPageNumber() + CommonCacheNames.SEPARATOR + pageable.getPageSize();
    }

    public static String formResponseSummariesDbLoad(UUID formId, Long questionId, String formResponsesIdentifier, Pageable pageable) {
        return "formResponseSummariesDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + questionId + CommonCacheNames.SEPARATOR + formResponsesIdentifier + CommonCacheNames.SEPARATOR + pageable.getPageNumber() + CommonCacheNames.SEPARATOR + pageable.getPageSize();
    }

    public static String individualFormResponseDbLoad(UUID formId, UUID formResponseId) {
        return "individualFormResponseDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + formResponseId;
    }

    public static String individualFormResponseByPageDbLoad(UUID formId, Long page) {
        return "individualFormResponseByPageDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + page;
    }

    public static String responseByQuestionDbLoad(UUID formId, Long questionId, Map<String, String> extraParams) {
        return "responseByQuestionDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + questionId + CommonCacheNames.SEPARATOR + extraParams.entrySet();
    }

    public static String formResponseCountDbLoad(UUID formId) {
        return "formResponseCountDbLoadLock" + CommonCacheNames.SEPARATOR + formId;
    }

    public static String formInfoDbLoad(UUID formId) {
        return "formInfoDbLoadLock" + CommonCacheNames.SEPARATOR + formId;
    }

    public static String defaultFormSettingsDbLoad(UUID userId) {
        return "defaultFormSettingsDbLoadLock" + CommonCacheNames.SEPARATOR + userId;
    }

    public static String formResponseDbLoad(UUID formId, UUID formResponseId) {
        return "formResponseDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + formResponseId;
    }

    public static String isResponseAlreadySubmittedDbLoad(UUID formId, String responderId) {
        return "isResponseAlreadySubmittedDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + responderId;
    }

    public static String recentlyUsedTemplatesDbLoad(UUID userId) {
        return "recentlyUsedTemplatesDbLoadLock" + CommonCacheNames.SEPARATOR + userId;
    }

    public static String templateDetailsDbLoad(Long templateId) {
        return "templateDetailsDbLoadLock" + CommonCacheNames.SEPARATOR + templateId;
    }

    public static String templateSummariesDbLoad() {
        return "templateSummariesDbLoadLock";
    }

    public static String formAccessorsDbLoad(UUID formId, Pageable pageable) {
        return "formAccessorsDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + pageable.getPageNumber() + CommonCacheNames.SEPARATOR + pageable.getPageSize();
    }

    public static String formAccessorRoleDbLoad(UUID formId, String email) {
        return "formAccessorRoleDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + email;
    }

    public static String questionDetailsDbLoad(UUID formId, Long questionId) {
        return "questionDetailsDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + questionId;
    }

    public static String questionSummariesDbLoad(UUID formId) {
        return "questionSummariesDbLoadLock" + CommonCacheNames.SEPARATOR + formId;
    }

    public static String questionSummaryDbLoad(UUID formId, Long questionId) {
        return "questionSummaryDbLoadLock" + CommonCacheNames.SEPARATOR + formId + CommonCacheNames.SEPARATOR + questionId;
    }

    public static String fileTypeDbLoad(String category) {
        return "fileTypeDbLoadLock" + CommonCacheNames.SEPARATOR + category;
    }

    public static String recentFormsDbLoad(UUID userId) {
        return "recentFormsDbLoadLock" + CommonCacheNames.SEPARATOR + userId;
    }

    public static String userSummaryDbLoad(String id, UserIdType userIdType) {
        return "userSummaryDbLoadLock" + CommonCacheNames.SEPARATOR + id + CommonCacheNames.SEPARATOR + userIdType;
    }
}
