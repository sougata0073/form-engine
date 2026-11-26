package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.dto.question.details.QuestionDetailsDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormDetailsDto {
    @NotNull
    @Valid
    private FormInfoDto formInfo;

    @NotNull
    private List<@Valid @NotNull QuestionDetailsDto> questions;

    public boolean isFormDetailsChanged(FormDetailsDto o) {
        if (questions.size() != o.questions.size()) {
            return true;
        }

        var thisQuestionsMapById = questions.stream().collect(Collectors.toMap(QuestionDetailsDto::getId, Function.identity()));
        var thatQuestionsMapById = o.questions.stream().collect(Collectors.toMap(QuestionDetailsDto::getId, Function.identity()));

        if (!thisQuestionsMapById.keySet().equals(thatQuestionsMapById.keySet())) {
            return true;
        }

        for (var entry : thisQuestionsMapById.entrySet()) {
            if (!Objects.equals(entry.getValue(), thatQuestionsMapById.get(entry.getKey()))) {
                return true;
            }
        }

        return formInfo.isFormInfoChanged(o.formInfo);
    }
}
