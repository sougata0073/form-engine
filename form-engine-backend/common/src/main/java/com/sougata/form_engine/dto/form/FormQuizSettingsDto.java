package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormQuizReleaseMarksOption;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormQuizSettingsDto {
    private Boolean isQuiz;
    private FormQuizReleaseMarksOption releaseMarksOption;
    private Boolean respondersCanSeeIncorrectAnswers;
    private Boolean respondersCanSeeCorrectAnswers;
    private Boolean respondersCanSeePointsReceived;
    private Integer questionPointValue;

    public boolean isFormQuizSettingChanged(FormQuizSettingsDto o) {
        return !Objects.equals(isQuiz, o.isQuiz)
                || !Objects.equals(questionPointValue, o.questionPointValue);
    }
}
