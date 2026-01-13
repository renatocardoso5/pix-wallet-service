package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.Wallet;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataWalletRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WalletRepositoryAdapter implements WalletRepository {

    private final SpringDataWalletRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public void save(Wallet wallet) {
        jpa.save(mapper.toEntity(wallet));
    }

    @Override
    public Optional<Wallet> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }
}
