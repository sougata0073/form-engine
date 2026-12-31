package com.sougata.form_data_service.formValidation.responseValidator;

import com.sougata.form_engine.dto.question.responseputrequest.ShortAnswerResponsePutReqDto;
import com.sougata.form_engine.dto.validation.config.NoneValidationConfig;
import com.sougata.form_engine.dto.validation.config.ShortAnswerValidationConfig;
import com.sougata.form_engine.exception.ResponseValidationException;
import com.sougata.form_engine.util.StringUtil;

public class ShortAnswerValidator {

    private static Double parseNumber(String response) {
        try {
            return Double.parseDouble(response);
        } catch (Exception e) {
            return null;
        }
    }

    public static class LengthMaxCharacterCount implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.MaxCharacterCount> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.MaxCharacterCount validationConfig) {
            if (validationRequestDto.getText().length() > validationConfig.getNumber()) {
                throw new ResponseValidationException(
                        String.format(
                                "Response can only have a maximum of %d characters", validationConfig.getNumber()
                        )
                );
            }

            return true;
        }

    }

    public static class LengthMinCharacterCount implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.MinCharacterCount> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.MinCharacterCount validationConfig) {
            if (validationRequestDto.getText().length() < validationConfig.getNumber()) {
                throw new ResponseValidationException(
                        String.format(
                                "Response must have a minimum of %d characters", validationConfig.getNumber()
                        )
                );
            }

            return true;
        }

    }

    public static class NumberIsNumber implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.IsNumber> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.IsNumber validationConfig) {
            if (parseNumber(validationRequestDto.getText()) == null) {
                throw new ResponseValidationException("Response must be a valid number");
            }
            return true;
        }

    }

    public static class NumberGreaterThan implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.GreaterThan> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.GreaterThan validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !(parsed > validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be greater than %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberGreaterThanOrEqualTo implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.GreaterThanOrEqualTo> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.GreaterThanOrEqualTo validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !(parsed >= validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be greater than or equal to %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberLessThan implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.LessThan> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.LessThan validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !(parsed < validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be less than %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberLessThanOrEqualTo implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.LessThanOrEqualTo> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.LessThanOrEqualTo validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !(parsed <= validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be less than or equal to %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberEqualTo implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.EqualTo> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.EqualTo validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !parsed.equals(validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be equal to %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberNotEqualTo implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.NotEqualTo> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.NotEqualTo validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || parsed.equals(validationConfig.getNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must not be equal to %f", validationConfig.getNumber())
                );
            }
            return true;
        }

    }

    public static class NumberBetween implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.Between> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.Between validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || !(parsed >= validationConfig.getFromNumber() && parsed <= validationConfig.getToNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must be between %f and %f", validationConfig.getFromNumber(), validationConfig.getToNumber())
                );
            }
            return true;
        }

    }

    public static class NumberNotBetween implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.NotBetween> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.NotBetween validationConfig) {
            Double parsed = parseNumber(validationRequestDto.getText());
            if (parsed == null || (parsed >= validationConfig.getFromNumber() && parsed <= validationConfig.getToNumber())) {
                throw new ResponseValidationException(
                        String.format("Response must not be between %f and %f", validationConfig.getFromNumber(), validationConfig.getToNumber())
                );
            }
            return true;
        }

    }

    public static class NumberWholeNumber implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.WholeNumber> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.WholeNumber validationConfig) {
            try {
                int parsed = Integer.parseInt(validationRequestDto.getText());
                if (parsed < 0) {
                    throw new ResponseValidationException("Response must be a whole number");
                }
            } catch (NumberFormatException e) {
                throw new ResponseValidationException("Response must be a whole number");
            }
            return true;
        }

    }

    public static class RegexMatches implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.Matches> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.Matches validationConfig) {
            String pattern = validationConfig.getText();
            if (pattern == null) {
                pattern = "";
            }

            if (validationRequestDto.getText() == null || !validationRequestDto.getText().matches(pattern)) {
                throw new ResponseValidationException("Response does not match the required pattern");
            }

            return true;
        }

    }

    public static class RegexDoesNotMatch implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.DoesNotMatch> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.DoesNotMatch validationConfig) {
            String pattern = validationConfig.getText();
            if (pattern == null) {
                pattern = "";
            }

            if (validationRequestDto.getText() != null && validationRequestDto.getText().matches(pattern)) {
                throw new ResponseValidationException("Response matches the pattern that should not be matched");
            }

            return true;
        }

    }

    public static class TextContains implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.Contains> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.Contains validationConfig) {
            if (validationRequestDto.getText() == null || validationConfig.getText() == null) {
                throw new ResponseValidationException(
                        String.format("Response must contain %s", validationConfig.getText())
                );
            }
            if (!validationRequestDto.getText().contains(validationConfig.getText())) {
                throw new ResponseValidationException(
                        String.format("Response must contain %s", validationConfig.getText())
                );
            }
            return true;
        }

    }

    public static class TextDoesNotContains implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.DoesNotContains> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.DoesNotContains validationConfig) {
            if (validationRequestDto.getText() == null || validationConfig.getText() == null) {
                return true;
            }
            if (validationRequestDto.getText().contains(validationConfig.getText())) {
                throw new ResponseValidationException(
                        String.format("Response must not contain %s", validationConfig.getText())
                );
            }
            return true;
        }

    }

    public static class TextEmail implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.Email> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.Email validationConfig) {
            if (validationRequestDto.getText() == null || !StringUtil.isEmail(validationRequestDto.getText())) {
                throw new ResponseValidationException("Response must be a valid email address");
            }
            return true;
        }

    }

    public static class TextUrl implements
            ResponseValidator<ShortAnswerResponsePutReqDto, ShortAnswerValidationConfig.Url> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, ShortAnswerValidationConfig.Url validationConfig) {
            if (validationRequestDto.getText() == null || !StringUtil.isUrl(validationRequestDto.getText())) {
                throw new ResponseValidationException("Response must be a valid URL");
            }
            return true;
        }

    }

    public static class None implements ResponseValidator<ShortAnswerResponsePutReqDto, NoneValidationConfig> {

        @Override
        public boolean isValid(ShortAnswerResponsePutReqDto validationRequestDto, NoneValidationConfig validationConfig) {
            return true;
        }

    }

}
