package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.PixKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPixKeyRepository extends JpaRepository<PixKeyEntity, UUID> {
    Optional<PixKeyEntity> findByTypeAndKey(PixKeyType type, String key);
}
