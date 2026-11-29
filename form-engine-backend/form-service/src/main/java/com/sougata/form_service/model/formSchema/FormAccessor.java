package com.sougata.form_service.model.formSchema;

import com.sougata.form_engine.constant.FormAccessorRole;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Entity
@Table(
        name = "form_accessors",
        schema = "form_schema",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "unique_user_id_form_id",
                        columnNames = {"user_id", "form_id"}
                )
        })
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@DynamicUpdate
public class FormAccessor {

    @Id
    @Tsid
    private Long id;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormAccessorRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Form form;

}
