package com.sougata.form_service.service.formSchema;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.dto.form.*;
import com.sougata.form_engine.dto.others.SuccessMessageDto;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FormAccessorService {

    FormAccessorsDto getFormAccessors(UUID formId, Pageable pageable);

    SuccessMessageDto addFormAccessors(UUID formId, FormAccessorsUpdateReq req);

    SuccessMessageDto updateFormAccessor(UUID formId, UUID formOwnerId, String accessorEmailId, FormAccessorUpdateReqDto updateReq);

    SuccessMessageDto removeFormAccessors(UUID formId, FormAccessorsDeleteReq req);

    FormOwnershipTransferResDto transferFormOwnership(UUID formId, UUID prevOwnerId, FormOwnershipTransferReqDto req);

    MatchesEitherFormAccessorRoleResDto matchesEitherFormAccessorRole(UUID formId, UUID userId, FormAccessorRole... rolesToMatch);

}