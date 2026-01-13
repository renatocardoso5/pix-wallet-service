package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.LedgerEntry;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.port.repository.LedgerRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataLedgerRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LedgerRepositoryAdapter implements LedgerRepository {

    private final SpringDataLedgerRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public void save(LedgerEntry entry) {
        jpa.save(mapper.toEntity(entry));
    }

    @Override
    public boolean existsByExternalRef(String externalRef) {
        return jpa.existsByExternalRef(externalRef);
    }

    @Override
    public List<LedgerEntry> findByWalletId(UUID walletId) {
        return jpa.findByWalletIdOrderByOccurredAtAsc(walletId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public long countByWalletIdAndOperation(UUID walletId, LedgerOperation operation) {
        return jpa.countByWalletIdAndOperation(walletId, operation.name());
    }
}
