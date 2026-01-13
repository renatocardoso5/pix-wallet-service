package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "idempotency",
        uniqueConstraints = @UniqueConstraint(name = "uq_idempotency", columnNames = {"scope","key"})
)
public class IdempotencyEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String scope;

    @Column(name = "key")
    private String key;

    @Column(nullable = false)
    private String status;

    @Type(JsonBinaryType.class)
    @Column(name = "response_body", columnDefinition = "jsonb")
    private String responseBody;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
