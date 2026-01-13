package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.Accessors;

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
@Table(name = "pix_transfers")
public class PixTransferEntity {

    @Id
    @Column(name = "end_to_end_id")
    private String endToEndId;

    @Column(name = "from_wallet_id")
    private UUID fromWalletId;

    @Column(name = "to_wallet_id")
    private UUID toWalletId;

    @Column(name = "to_pix_key")
    private String toPixKey;

    @Column(name = "amount_cents")
    private Long amountCents;

    private String status;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
