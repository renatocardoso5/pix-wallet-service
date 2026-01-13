package org.com.br.enterprise.pixwallet.application.usecase;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.result.BalanceResult;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetBalanceUseCase {

    private final WalletBalanceRepository walletBalanceRepository;

    public BalanceResult execute(UUID walletId) {
        WalletBalance balance = walletBalanceRepository.findByWalletId(walletId)
                .orElseThrow(() -> new NotFoundException("Wallet not found"));
        return new BalanceResult(balance.getBalance().toCents());
    }
}
