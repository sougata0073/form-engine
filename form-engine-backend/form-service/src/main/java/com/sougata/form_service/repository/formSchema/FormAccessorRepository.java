package com.sougata.form_service.repository.formSchema;

import com.sougata.form_service.model.formSchema.FormAccessor;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FormAccessorRepository extends JpaRepository<FormAccessor, Long> {

    @Query(value = """
            select fa.user_email_id userEmailId, fa.role role
            from form_schema.form_accessors fa
            where fa.form_id = :formId
            order by fa.id
            """, nativeQuery = true
    )
    List<Tuple> findAllByFormId(UUID formId, Pageable pageable);

    Optional<FormAccessor> findByForm_IdAndUserEmailId(UUID formId, String userEmailId);

}
