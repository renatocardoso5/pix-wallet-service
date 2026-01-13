package org.com.br.enterprise.pixwallet.domain.port.repository;

import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;

import java.util.Optional;
import java.util.UUID;

public interface WalletBalanceRepository {
    WalletBalance loadForUpdate(UUID walletId);
    void save(WalletBalance balance);
    Optional<WalletBalance> findByWalletId(UUID walletId);
}
