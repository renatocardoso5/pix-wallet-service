package org.com.br.enterprise.pixwallet.domain.port.repository;

import org.com.br.enterprise.pixwallet.domain.model.LedgerEntry;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;

import java.util.List;
import java.util.UUID;

public interface LedgerRepository {
    void save(LedgerEntry entry);
    boolean existsByExternalRef(String externalRef);
    List<LedgerEntry> findByWalletId(UUID walletId);
    long countByWalletIdAndOperation(UUID walletId, LedgerOperation operation);
}
