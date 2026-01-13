package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.PixTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPixTransferRepository extends JpaRepository<PixTransferEntity, String> {
}
