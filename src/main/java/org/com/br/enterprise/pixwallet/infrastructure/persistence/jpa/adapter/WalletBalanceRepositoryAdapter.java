package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.WalletBalanceEntity;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataWalletBalanceRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WalletBalanceRepositoryAdapter implements WalletBalanceRepository {

    private final SpringDataWalletBalanceRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public WalletBalance loadForUpdate(UUID walletId) {
        WalletBalanceEntity entity = jpa.lockByWalletId(walletId);
        return mapper.toDomain(entity);
    }

    @Override
    public void save(WalletBalance balance) {
        jpa.save(mapper.toEntity(balance));
    }

    @Override
    public Optional<WalletBalance> findByWalletId(UUID walletId) {
        return jpa.findById(walletId).map(mapper::toDomain);
    }
}
