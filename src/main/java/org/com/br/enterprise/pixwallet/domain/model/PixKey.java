package org.com.br.enterprise.pixwallet.domain.model;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class PixKey {

    private final UUID id;
    private final UUID walletId;
    private final PixKeyType type;
    private final String key;
    private final LocalDateTime createdAt;

    public PixKey(UUID id, UUID walletId, PixKeyType type, String key, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id);
        this.walletId = Objects.requireNonNull(walletId);
        this.type = Objects.requireNonNull(type);
        this.key = Objects.requireNonNull(key);
        this.createdAt = Objects.requireNonNull(createdAt);

        validate();
    }

    private void validate() {
        if (key.isBlank()) {
            throw new IllegalArgumentException("Pix key cannot be blank");
        }
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getKey() {
        return key;
    }

    public PixKeyType getType() {
        return type;
    }

    public UUID getWalletId() {
        return walletId;
    }
}
