package com.sougata.form_engine.dto.pgfunctionparameter;

import com.github.f4b6a3.tsid.TsidCreator;
import com.sougata.form_engine.dto.form.FormAccessorsUpdateReq;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormAccessorsInsertUpdate {

    private List<FormAccessorInsertUpdate> accessors;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FormAccessorInsertUpdate extends FormAccessorsUpdateReq.FormAccessorUpdateReq {
        private Long id = TsidCreator.getTsid().toLong();
    }

}
