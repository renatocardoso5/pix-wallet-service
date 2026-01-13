package org.com.br.enterprise.pixwallet.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Wallet {

    private final UUID id;
    private final String userId;
    private final LocalDateTime createdAt;

    public Wallet(UUID id, String userId, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public UUID getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
