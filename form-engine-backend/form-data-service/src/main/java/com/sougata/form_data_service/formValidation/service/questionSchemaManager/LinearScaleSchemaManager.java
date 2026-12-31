package com.sougata.form_data_service.formValidation.service.questionSchemaManager;

import com.sougata.form_data_service.formValidation.service.QuestionSchemaManager;
import com.sougata.form_engine.constant.QuestionType;
import com.sougata.form_engine.dto.question.details.LinearScaleDetailsDto;
import com.sougata.form_engine.dto.question.responseputrequest.LinearScaleResponsePutReqDto;
import com.sougata.form_engine.exception.ResponseValidationException;
import org.springframework.stereotype.Service;

@Service("LINEAR_SCALE_QUESTION_SCHEMA_MANAGER")
public class LinearScaleSchemaManager extends QuestionSchemaManager<LinearScaleDetailsDto, LinearScaleResponsePutReqDto> {

    @Override
    public boolean validateResponse(LinearScaleResponsePutReqDto validationDto, LinearScaleDetailsDto ls) {
        Integer toNumber = ls.getToNumber();

        if (validationDto.getScale() > toNumber) {
            throw new ResponseValidationException(
                    String.format(
                            "Maximum scale limit is %d but provided %d",
                            toNumber,
                            validationDto.getScale()
                    )
            );
        }

        return true;
    }

    @Override
    public QuestionType getQuestionType() {
        return QuestionType.LINEAR_SCALE;
    }

}
