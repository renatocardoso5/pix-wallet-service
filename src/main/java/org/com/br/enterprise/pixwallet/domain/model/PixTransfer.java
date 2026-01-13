package org.com.br.enterprise.pixwallet.domain.model;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class PixTransfer {

    private final String endToEndId;
    private final UUID fromWalletId;
    private final UUID toWalletId;
    private final String toPixKey;
    private final Money amount;
    private PixTransferStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PixTransfer(String endToEndId, UUID fromWalletId, UUID toWalletId, String toPixKey,
            Money amount, PixTransferStatus status, LocalDateTime createdAt) {
        this.endToEndId = Objects.requireNonNull(endToEndId);
        this.fromWalletId = Objects.requireNonNull(fromWalletId);
        this.toWalletId = Objects.requireNonNull(toWalletId);
        this.toPixKey = Objects.requireNonNull(toPixKey);
        this.amount = Objects.requireNonNull(amount);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }

    public void changeStatus(PixTransferStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public String getEndToEndId() {
        return endToEndId;
    }

    public UUID getFromWalletId() {
        return fromWalletId;
    }

    public UUID getToWalletId() {
        return toWalletId;
    }

    public String getToPixKey() {
        return toPixKey;
    }

    public Money getAmount() {
        return amount;
    }

    public PixTransferStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
