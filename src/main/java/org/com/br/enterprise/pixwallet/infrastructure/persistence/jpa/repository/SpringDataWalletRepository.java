package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository;

import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.WalletEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataWalletRepository extends JpaRepository<WalletEntity, UUID> {
}
