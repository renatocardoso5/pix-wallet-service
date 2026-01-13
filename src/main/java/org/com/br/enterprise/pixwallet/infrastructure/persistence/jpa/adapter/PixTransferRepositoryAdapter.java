package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.PixTransfer;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixTransferRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataPixTransferRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PixTransferRepositoryAdapter implements PixTransferRepository {

    private final SpringDataPixTransferRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public Optional<PixTransfer> findByEndToEndId(String endToEndId) {
        return jpa.findById(endToEndId).map(mapper::toDomain);
    }

    @Override
    public void save(PixTransfer transfer) {
        jpa.save(mapper.toEntity(transfer));
    }
}
