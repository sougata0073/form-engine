package com.sougata.form_service.repository.formSchema;

import com.sougata.form_engine.constant.FormAccessorRole;
import com.sougata.form_engine.constant.cache.FormCacheNames;
import com.sougata.form_service.model.formSchema.FormAccessor;
import jakarta.persistence.Tuple;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FormAccessorRepository extends JpaRepository<FormAccessor, Long> {

    @Query(value = """
            select fa.user_email_id userEmailId, fa.role role
            from form_schema.form_accessors fa
            where fa.form_id = :formId
            order by
            case
                when fa.role = 'OWNER' then 0
                else 1
            end asc,
            fa.id asc
            """, nativeQuery = true
    )
    List<Tuple> findAllByFormId(UUID formId, Pageable pageable);

    Optional<FormAccessor> findByForm_IdAndUserEmailId(UUID formId, String userEmailId);

    @Transactional
    @Modifying
    @Query(value = """
            delete
            from form_schema.form_accessors fa
            where fa.form_id = :formId
            and fa.user_email_id in :userEmailIds
            """, nativeQuery = true)
    void deleteByFormIdAndUserEmailIds(UUID formId, List<String> userEmailIds);

    @Transactional
    @Modifying
    @Query(value = """
            insert into form_schema.form_accessors (id, user_email_id, role, form_id)
            select (accessors ->> 'id')::bigint,
                    accessors ->> 'email',
                    accessors ->> 'role',
                    :formId
            from jsonb_array_elements(cast(:formAccessorsJson as jsonb) -> 'accessors') as accessors
            on conflict (user_email_id, form_id)
            do update
            set role = excluded.role
            """, nativeQuery = true)
    void insertUpdateFormAccessors(UUID formId, String formAccessorsJson);

    @Cacheable(
            cacheNames = {FormCacheNames.FORM_ACCESSOR_ROLE},
            key = "'formId=' + #formId + '::userEmailId=' + #userEmailId"
    )
    @Query(value = """
            select fa.role
            from form_schema.form_accessors fa
            where fa.form_id = :formId
            and fa.user_email_id = :userEmailId
            """, nativeQuery = true)
    Optional<FormAccessorRole> findRoleByFormIdAndUserEmailId(UUID formId, String userEmailId);

}
