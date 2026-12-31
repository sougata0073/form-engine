package com.sougata.form_data_service.formValidation.responseValidator;

import com.sougata.form_engine.dto.question.responseputrequest.CheckboxResponsePutReqDto;
import com.sougata.form_engine.dto.validation.config.CheckboxValidationConfig;
import com.sougata.form_engine.dto.validation.config.NoneValidationConfig;
import com.sougata.form_engine.exception.ResponseValidationException;

public class CheckboxValidator {

    public static class SelectAtLeast implements
            ResponseValidator<CheckboxResponsePutReqDto, CheckboxValidationConfig.SelectAtLeast> {

        @Override
        public boolean isValid(CheckboxResponsePutReqDto validationRequestDto, CheckboxValidationConfig.SelectAtLeast validationConfig) {
            if (validationRequestDto.getResponseOptionIds().size() < validationConfig.getNumber()) {
                throw new ResponseValidationException(
                        String.format(
                                "Please select at least %d option(s). Currently %d selected.",
                                validationConfig.getNumber(),
                                validationRequestDto.getResponseOptionIds().size()
                        )
                );
            }

            return true;
        }

    }

    public static class SelectAtMost implements
            ResponseValidator<CheckboxResponsePutReqDto, CheckboxValidationConfig.SelectAtMost> {

        @Override
        public boolean isValid(CheckboxResponsePutReqDto validationRequestDto, CheckboxValidationConfig.SelectAtMost validationConfig) {
            if (validationRequestDto.getResponseOptionIds().size() > validationConfig.getNumber()) {
                throw new ResponseValidationException(
                        String.format(
                                "Please select at most %d option(s). Currently %d selected.",
                                validationConfig.getNumber(),
                                validationRequestDto.getResponseOptionIds().size()
                        )
                );
            }

            return true;
        }

    }

    public static class SelectExactly implements
            ResponseValidator<CheckboxResponsePutReqDto, CheckboxValidationConfig.SelectExactly> {

        @Override
        public boolean isValid(CheckboxResponsePutReqDto validationRequestDto, CheckboxValidationConfig.SelectExactly validationConfig) {
            if (validationRequestDto.getResponseOptionIds().size() != validationConfig.getNumber()) {
                throw new ResponseValidationException(
                        String.format(
                                "Please select exactly %d option(s). Currently %d selected.",
                                validationConfig.getNumber(),
                                validationRequestDto.getResponseOptionIds().size()
                        )
                );
            }

            return true;
        }

    }

    public static class None implements ResponseValidator<CheckboxResponsePutReqDto, NoneValidationConfig> {

        @Override
        public boolean isValid(CheckboxResponsePutReqDto validationRequestDto, NoneValidationConfig validationConfig) {
            return true;
        }

    }

}
