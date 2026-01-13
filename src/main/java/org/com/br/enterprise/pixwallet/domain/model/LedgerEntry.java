package org.com.br.enterprise.pixwallet.domain.model;

import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;

import java.time.LocalDateTime;
import java.util.UUID;

public record LedgerEntry(UUID id, UUID walletId, LedgerDirection direction, Money amount,
                          LedgerOperation operation, String externalRef, LocalDateTime occurredAt) {
}
