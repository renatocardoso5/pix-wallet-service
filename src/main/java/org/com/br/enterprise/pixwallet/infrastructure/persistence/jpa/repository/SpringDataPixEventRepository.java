package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.PixEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPixEventRepository extends JpaRepository<PixEventEntity, String> {
}
