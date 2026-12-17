package com.sougata.form_engine.dto.form;

import com.sougata.form_engine.constant.FormAccessorRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MatchesEitherFormAccessorRoleReqDto {
    @NotNull
    private List<@NotNull FormAccessorRole> rolesToMatch;
}
