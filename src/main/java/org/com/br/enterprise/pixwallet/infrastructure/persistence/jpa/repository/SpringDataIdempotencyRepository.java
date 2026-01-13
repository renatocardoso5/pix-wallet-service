package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataIdempotencyRepository extends JpaRepository<IdempotencyEntity, UUID> {

    Optional<IdempotencyEntity> findByScopeAndKey(String scope, String key);
}
