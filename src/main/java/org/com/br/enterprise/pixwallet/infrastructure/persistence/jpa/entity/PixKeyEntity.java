package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;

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
@Table(name = "pix_keys",
        uniqueConstraints = @UniqueConstraint(name = "uq_pix_key", columnNames = {"type", "key"})
)
public class PixKeyEntity {

    @Id
    private UUID id;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PixKeyType type;

    @Column(name = "key", nullable = false)
    private String key;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
