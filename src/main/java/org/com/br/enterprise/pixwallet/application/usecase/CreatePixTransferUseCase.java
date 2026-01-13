package org.com.br.enterprise.pixwallet.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.command.CreatePixTransferCommand;
import org.com.br.enterprise.pixwallet.application.dto.result.PixTransferResult;
import org.com.br.enterprise.pixwallet.application.exception.InsufficientFundsException;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.application.exception.ValidationException;
import org.com.br.enterprise.pixwallet.application.service.IdempotencyService;
import org.com.br.enterprise.pixwallet.domain.model.*;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;
import org.com.br.enterprise.pixwallet.domain.port.repository.*;
import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.com.br.enterprise.pixwallet.infrastructure.logging.FinancialLogger;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreatePixTransferUseCase {

    private final WalletRepository walletRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PixTransferRepository pixTransferRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final LedgerRepository ledgerRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;
    private final IdempotencyService idempotencyService;

    @Transactional
    public PixTransferResult execute(CreatePixTransferCommand cmd, String idempotencyKey) {

        var cached = idempotencyService.tryStart("PIX_TRANSFER", idempotencyKey, cmd, PixTransferResult.class);

        if (cached.isPresent()) {
            FinancialLogger.info("pix.transfer.duplicate", Map.of("idempotencyKey", idempotencyKey,
                    "endToEndId", cached.get().endToEndId()));
            return cached.get();
        }

        try {
            walletRepository.findById(cmd.fromWalletId())
                    .orElseThrow(() -> new NotFoundException("From wallet not found"));

            PixKey destPixKey = pixKeyRepository.findByTypeAndKey(cmd.toPixKeyType(), cmd.toPixKey())
                    .orElseThrow(() -> new NotFoundException("Destination pix key not found"));

            UUID toWalletId = destPixKey.getWalletId();
            UUID fromWalletId = cmd.fromWalletId();

            if (fromWalletId.equals(toWalletId)) {
                throw new ValidationException("Cannot transfer to the same wallet");
            }

            Money amount = Money.ofCents(cmd.amountCents());
            String endToEndId = idGenerator.newEndToEndId();

            String debitExternalRef = "PIX_OUT:" + endToEndId;

            WalletBalance fromBalance = walletBalanceRepository.loadForUpdate(fromWalletId);

            if (fromBalance.getBalance().toCents() < amount.toCents()) {
                FinancialLogger.info("pix.transfer.rejected", Map.of("endToEndId", endToEndId,
                        "walletId", fromWalletId, "amount", amount.toCents(), "reason", "INSUFFICIENT_FUNDS"));
                throw new InsufficientFundsException("Insufficient balance");
            }


            if (!ledgerRepository.existsByExternalRef(debitExternalRef)) {
                LedgerEntry debit = new LedgerEntry(idGenerator.newId(), fromWalletId, LedgerDirection.DEBIT, amount,
                        LedgerOperation.PIX_TRANSFER_DEBIT, debitExternalRef, clock.now());
                ledgerRepository.save(debit);

                FinancialLogger.info("ledger.entry.created", Map.of("entryId", debit.id(), "walletId", fromWalletId,
                        "endToEndId", endToEndId, "amount", amount.toCents(), "direction", "DEBIT",
                        "operation", "PIX_TRANSFER_DEBIT"));

                fromBalance.debit(amount);
                walletBalanceRepository.save(fromBalance);
            }

            PixTransfer transfer = new PixTransfer(endToEndId, fromWalletId, toWalletId, cmd.toPixKey(),
                    amount, PixTransferStatus.PENDING, clock.now());
            pixTransferRepository.save(transfer);

            FinancialLogger.info("pix.transfer.created", Map.of("endToEndId", transfer.getEndToEndId(),
                    "fromWalletId", fromWalletId, "toWalletId", toWalletId, "amount", amount.toCents(),
                    "idempotencyKey", idempotencyKey, "status", "PENDING"));

            PixTransferResult result = new PixTransferResult(endToEndId, PixTransferStatus.PENDING);
            idempotencyService.complete("PIX_TRANSFER", idempotencyKey, result);
            return result;

        } catch (Exception e) {
            FinancialLogger.info("pix.transfer.failed", Map.of("idempotencyKey", idempotencyKey,
                    "error", e.getClass().getSimpleName()));
            idempotencyService.fail("PIX_TRANSFER", idempotencyKey);
            throw e;
        }
    }
}
