package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.LedgerEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataLedgerRepository extends JpaRepository<LedgerEntryEntity, UUID> {
    boolean existsByExternalRef(String externalRef);
    List<LedgerEntryEntity> findByWalletIdOrderByOccurredAtAsc(UUID walletId);
    long countByWalletIdAndOperation(UUID walletId, String operation);
}
