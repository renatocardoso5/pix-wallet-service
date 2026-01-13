package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.PixKey;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixKeyRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataPixKeyRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PixKeyRepositoryAdapter implements PixKeyRepository {

    private final SpringDataPixKeyRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public void save(PixKey pixKey) {
        jpa.save(mapper.toEntity(pixKey));
    }

    @Override
    public Optional<PixKey> findByTypeAndKey(PixKeyType type, String key) {
        return jpa.findByTypeAndKey(type, key).map(mapper::toDomain);
    }
}
