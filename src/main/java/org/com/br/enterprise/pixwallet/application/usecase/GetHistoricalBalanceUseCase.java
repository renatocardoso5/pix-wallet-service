package org.com.br.enterprise.pixwallet.application.usecase;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.result.BalanceResult;
import org.com.br.enterprise.pixwallet.domain.model.LedgerEntry;
import org.com.br.enterprise.pixwallet.domain.model.Money;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.port.repository.LedgerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetHistoricalBalanceUseCase {

    private final LedgerRepository ledgerRepository;

    public BalanceResult execute(UUID walletId) {

        var entries = ledgerRepository.findByWalletId(walletId);

        Money balance = Money.ofCents(0);

        for (LedgerEntry e : entries) {
            if (e.direction() == LedgerDirection.CREDIT) {
                balance = balance.add(e.amount());
            } else {
                balance = balance.subtract(e.amount());
            }
        }

        return new BalanceResult(balance.toCents());
    }
}
