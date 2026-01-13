package org.com.br.enterprise.pixwallet.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.command.DepositCommand;
import org.com.br.enterprise.pixwallet.application.dto.result.BalanceResult;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.application.service.IdempotencyService;
import org.com.br.enterprise.pixwallet.domain.model.LedgerEntry;
import org.com.br.enterprise.pixwallet.domain.model.Money;
import org.com.br.enterprise.pixwallet.domain.model.Wallet;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.port.repository.LedgerRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletRepository;
import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.com.br.enterprise.pixwallet.infrastructure.logging.FinancialLogger;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class DepositUseCase {

    private final WalletRepository walletRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final LedgerRepository ledgerRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;
    private final IdempotencyService idempotencyService;

    @Transactional
    public BalanceResult execute(DepositCommand command, String idempotencyKey) {

        var cached = idempotencyService.tryStart("DEPOSIT", idempotencyKey, command, BalanceResult.class);
        if (cached.isPresent()) {
            FinancialLogger.info("deposit.duplicate", Map.of("walletId", command.walletId(),
                    "idempotencyKey", idempotencyKey, "balance", cached.get().balanceCents()));
            return cached.get();
        }

        try {
            Wallet wallet = walletRepository.findById(command.walletId())
                    .orElseThrow(() -> new NotFoundException("Wallet not found"));

            WalletBalance balance = walletBalanceRepository.loadForUpdate(wallet.getId());

            Money amount = Money.ofCents(command.amountCents());

            String externalRef = "DEPOSIT:" + idempotencyKey;

            if (ledgerRepository.existsByExternalRef(externalRef)) {
                BalanceResult result = new BalanceResult(balance.getBalance().toCents());
                FinancialLogger.info("deposit.ignored", Map.of("walletId", wallet.getId(),
                        "idempotencyKey", idempotencyKey, "reason", "LEDGER_ALREADY_EXISTS"));
                idempotencyService.complete("DEPOSIT", idempotencyKey, result);
                return result;
            }

            LedgerEntry entry = new LedgerEntry(idGenerator.newId(), wallet.getId(), LedgerDirection.CREDIT,
                    amount, LedgerOperation.DEPOSIT, externalRef, clock.now());

            ledgerRepository.save(entry);

            FinancialLogger.info("ledger.entry.created", Map.of("entryId", entry.id(), "walletId", wallet.getId(),
                    "amount", amount.toCents(), "direction", "CREDIT", "operation", "DEPOSIT",
                    "externalRef", externalRef));

            balance.credit(amount);
            walletBalanceRepository.save(balance);

            FinancialLogger.info("deposit.completed", Map.of("walletId", wallet.getId(),
                    "amount", amount.toCents(), "newBalance", balance.getBalance().toCents(),
                    "idempotencyKey", idempotencyKey));

            BalanceResult result = new BalanceResult(balance.getBalance().toCents());

            idempotencyService.complete("DEPOSIT", idempotencyKey, result);
            return result;

        } catch (Exception e) {
            FinancialLogger.info("deposit.failed", Map.of("walletId", command.walletId(),
                    "idempotencyKey", idempotencyKey, "error", e.getClass().getSimpleName()));
            idempotencyService.fail("DEPOSIT", idempotencyKey);
            throw e;
        }
    }
}
