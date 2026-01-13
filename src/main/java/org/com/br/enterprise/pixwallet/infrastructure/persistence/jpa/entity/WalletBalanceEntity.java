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
@Table(name = "wallet_balance")
public class WalletBalanceEntity {

    @Id
    @Column(name = "wallet_id")
    private UUID walletId;

    @Column(name = "balance_cents", nullable = false)
    private Long balanceCents;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
