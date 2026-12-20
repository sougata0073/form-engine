package com.sougata.form_service.service.formSchema.questionManager;

import com.sougata.form_engine.constant.QuestionType;
import com.sougata.form_engine.dto.others.FileTypeDetails;
import com.sougata.form_engine.dto.question.details.FileUploadDetailsDto;
import com.sougata.form_engine.dto.question.schemaaddrequest.FileUploadAddReqDto;
import com.sougata.form_engine.dto.question.schemaupdatereq.FileUploadUpdateReqDto;
import com.sougata.form_engine.dto.template.questionTemplate.FileUploadTemplateDetails;
import com.sougata.form_service.exception.FileTypeNotFoundException;
import com.sougata.form_service.exception.QuestionNotFoundException;
import com.sougata.form_service.model.FileType;
import com.sougata.form_service.model.formSchema.FileUpload;
import com.sougata.form_service.model.formSchema.Form;
import com.sougata.form_service.model.formSchema.Question;
import com.sougata.form_service.repository.formSchema.FileUploadRepository;
import com.sougata.form_service.repository.formSchema.QuestionRepository;
import com.sougata.form_service.service.common.CommonService;
import com.sougata.form_service.service.formSchema.FormService;
import com.sougata.form_service.service.formSchema.FormServiceCached;
import com.sougata.form_service.service.formSchema.QuestionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("FILE_UPLOAD_QUESTION_MANAGER")
public class FileUploadManager extends QuestionManager<FileUpload, FileUploadAddReqDto, FileUploadUpdateReqDto, FileUploadDetailsDto, FileUploadTemplateDetails> {

    private final FileUploadRepository fileUploadRepository;
    private final CommonService commonService;

    public FileUploadManager(FileUploadRepository fileUploadRepository, FormService formService, QuestionRepository questionRepository, FormServiceCached formServiceCached, CommonService commonService) {
        super(questionRepository, formService, formServiceCached);
        this.fileUploadRepository = fileUploadRepository;
        this.commonService = commonService;
    }

    @Override
    public FileUploadDetailsDto get(UUID formId, Long questionId) {
        return toQuestionDetailsDto(fileUploadRepository.findByQuestionId(questionId).orElseThrow(() -> new QuestionNotFoundException(questionId)));
    }

    @Override
    @Transactional
    public FileUploadDetailsDto create(UUID formId, UUID userId, FileUploadAddReqDto questionAddReq) {
        var newFu = new FileUpload();

        var question = createQuestion(questionAddReq, formId, userId);

        setPropertiesForNew(questionAddReq, newFu, question);

        var saved = fileUploadRepository.save(newFu);

        return toQuestionDetailsDto(saved, question);
    }

    @Override
    @Transactional
    public FileUploadDetailsDto create(UUID formId, Long questionId, FileUploadAddReqDto questionAddReq) {
        var newFu = new FileUpload();

        var question = updateQuestion(questionId, questionAddReq);

        setPropertiesForNew(questionAddReq, newFu, question);

        var saved = fileUploadRepository.save(newFu);

        return toQuestionDetailsDto(saved, question);
    }

    @Override
    @Transactional
    public FileUploadDetailsDto update(UUID formId, Long questionId, FileUploadUpdateReqDto questionUpdateReq) {
        FileUpload fu = fileUploadRepository.findByQuestionId(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(QuestionType.FILE_UPLOAD, questionId));

        var question = updateQuestion(questionId, questionUpdateReq);

        questionUpdateReq.getUpdateFields().forEach(field -> {
            if (FileUploadUpdateReqDto.Fields.maxFileSize.equals(field)) {
                fu.setMaxFileSize(questionUpdateReq.getMaxFileSize());
            } else if (FileUploadUpdateReqDto.Fields.allowedFileCategories.equals(field)) {

                var categories = questionUpdateReq.getAllowedFileCategories();
                var fileTypes = categories.stream()
                        .map(category ->
                                Optional.ofNullable(commonService.getFileTypeByCategory(category))
                                        .orElseThrow(() -> new FileTypeNotFoundException(category))
                        ).collect(Collectors.toList());

                fu.getAllowedFileTypes().clear();

                fu.setAllowedFileTypes(fileTypes);
            }
        });

        return toQuestionDetailsDto(fileUploadRepository.save(fu), question);
    }

    @Override
    public FileUploadDetailsDto toQuestionDetailsDto(FileUpload childQuestion) {
        return toQuestionDetailsDto(childQuestion, childQuestion.getQuestion());
    }

    @Override
    public FileUploadDetailsDto toQuestionDetailsDto(FileUpload childQuestion, Question parentQuestion) {
        var f = new FileUploadDetailsDto();

        populateCommonFields(parentQuestion, f);

        f.setAllowedFileTypes(childQuestion.getAllowedFileTypes().stream()
                .map(ft -> new FileTypeDetails(ft.getCategory(), Arrays.asList(ft.getMimeTypes())))
                .toList()
        );
        f.setMaxFileSize(childQuestion.getMaxFileSize());

        return f;
    }

    @Override
    public FileUploadAddReqDto toQuestionAddReq(FileUploadDetailsDto questionRes) {
        var f = new FileUploadAddReqDto();

        populateCommonFields(questionRes, f);

        f.setAllowedFileCategories(
                questionRes.getAllowedFileTypes().stream()
                        .map(FileTypeDetails::getCategory)
                        .toList()
        );
        f.setMaxFileSize(questionRes.getMaxFileSize());

        return f;
    }

    @Override
    @Transactional
    public FileUploadDetailsDto createFromTemplate(FileUploadTemplateDetails template, Form form) {
        var f = new FileUpload();

        var question = createQuestionFromTemplate(template, form);

        f.setQuestion(question);
        f.setMaxFileSize(template.getMaxFileSize());
        f.setAllowedFileTypes(template.getAllowedFileTypes().stream().map(ft ->
                        Optional.ofNullable(commonService.getFileTypeByCategory(ft.getCategory()))
                                .orElseThrow(() -> new FileTypeNotFoundException(ft.getCategory()))
                ).toList()
        );

        return toQuestionDetailsDto(fileUploadRepository.save(f), question);
    }

    @Override
    public QuestionType getQuestionType() {
        return QuestionType.FILE_UPLOAD;
    }

    @Override
    public void delete(Long questionId) {
        fileUploadRepository.deleteQuestion(questionId);
    }

    private void setPropertiesForNew(FileUploadAddReqDto source, FileUpload target, Question question) {
        List<String> categories = source.getAllowedFileCategories();
        List<FileType> fileTypes = categories.stream()
                .map(category ->
                        Optional.ofNullable(commonService.getFileTypeByCategory(category))
                                .orElseThrow(() -> new FileTypeNotFoundException(category))
                ).collect(Collectors.toList());

        target.setQuestion(question);
        target.setMaxFileSize(source.getMaxFileSize());
        target.setAllowedFileTypes(fileTypes);
    }
}
