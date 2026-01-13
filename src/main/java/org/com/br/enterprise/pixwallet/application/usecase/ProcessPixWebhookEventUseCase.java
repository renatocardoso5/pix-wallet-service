package org.com.br.enterprise.pixwallet.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.command.ProcessPixWebhookCommand;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.application.service.PixStateMachine;
import org.com.br.enterprise.pixwallet.domain.model.*;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;
import org.com.br.enterprise.pixwallet.domain.port.repository.LedgerRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixEventRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixTransferRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.com.br.enterprise.pixwallet.infrastructure.logging.FinancialLogger;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProcessPixWebhookEventUseCase {

    private final PixTransferRepository pixTransferRepository;
    private final PixEventRepository pixEventRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final LedgerRepository ledgerRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;
    private final PixStateMachine stateMachine;

    @Transactional
    public void execute(ProcessPixWebhookCommand cmd) {

        FinancialLogger.info("pix.webhook.received", Map.of("eventId", cmd.eventId(),
                "endToEndId", cmd.endToEndId(), "eventType", cmd.eventType()));

        if (pixEventRepository.existsByEventId(cmd.eventId())) {
            FinancialLogger.info("pix.webhook.ignored", Map.of("eventId", cmd.eventId(),
                    "endToEndId", cmd.endToEndId(), "reason", "DUPLICATE_EVENT"));
            return;
        }

        PixEvent event = new PixEvent(cmd.eventId(), cmd.endToEndId(), cmd.eventType(), cmd.occurredAt());
        pixEventRepository.saveReceivedEvent(event);

        PixTransfer transfer = pixTransferRepository.findByEndToEndId(cmd.endToEndId())
                .orElseThrow(() -> new NotFoundException("Transfer not found"));

        PixTransferStatus current = transfer.getStatus();
        PixTransferStatus next = stateMachine.apply(current, cmd.eventType());

        FinancialLogger.info("pix.state.evaluated", Map.of("endToEndId", cmd.endToEndId(),
                "currentState", current, "eventType", cmd.eventType(), "nextState", next));

        if (next == current) {
            pixEventRepository.markApplied(cmd.eventId());
            FinancialLogger.info("pix.state.noop", Map.of("eventId", cmd.eventId(),
                    "endToEndId", cmd.endToEndId(), "state", current));
            return;
        }

        UUID a = transfer.getFromWalletId();
        UUID b = transfer.getToWalletId();
        UUID first = (a.toString().compareTo(b.toString()) < 0) ? a : b;
        UUID second = first.equals(a) ? b : a;

        WalletBalance firstBalance = walletBalanceRepository.loadForUpdate(first);
        WalletBalance secondBalance = walletBalanceRepository.loadForUpdate(second);

        WalletBalance fromBalance = first.equals(a) ? firstBalance : secondBalance;
        WalletBalance toBalance   = first.equals(b) ? firstBalance : secondBalance;

        Money amount = transfer.getAmount();

        if (next == PixTransferStatus.CONFIRMED) {

            String creditExternalRef = "PIX_IN:" + transfer.getEndToEndId();

            if (!ledgerRepository.existsByExternalRef(creditExternalRef)) {
                LedgerEntry credit = new LedgerEntry(idGenerator.newId(), transfer.getToWalletId(),
                        LedgerDirection.CREDIT, amount, LedgerOperation.PIX_TRANSFER_CREDIT, creditExternalRef,
                        clock.now());
                ledgerRepository.save(credit);

                FinancialLogger.info("ledger.entry.created", Map.of("entryId", credit.id(),
                        "walletId", transfer.getToWalletId(), "endToEndId", transfer.getEndToEndId(),
                        "amount", amount.toCents(), "direction", "CREDIT",
                        "operation", "PIX_TRANSFER_CREDIT"));

                toBalance.credit(amount);
                walletBalanceRepository.save(toBalance);
            }
        }

        if (next == PixTransferStatus.REJECTED) {

            String reversalExternalRef = "PIX_REVERSAL:" + transfer.getEndToEndId();

            if (!ledgerRepository.existsByExternalRef(reversalExternalRef)) {
                LedgerEntry reversal = new LedgerEntry(idGenerator.newId(), transfer.getFromWalletId(),
                        LedgerDirection.CREDIT, amount, LedgerOperation.PIX_TRANSFER_REVERSAL, reversalExternalRef,
                        clock.now());
                ledgerRepository.save(reversal);

                FinancialLogger.info("ledger.entry.created", Map.of("entryId", reversal.id(),
                        "walletId", transfer.getFromWalletId(), "endToEndId", transfer.getEndToEndId(),
                        "amount", amount.toCents(), "direction", "CREDIT",
                        "operation", "PIX_TRANSFER_REVERSAL"));

                fromBalance.credit(amount);
                walletBalanceRepository.save(fromBalance);
            }
        }

        transfer.changeStatus(next);
        pixTransferRepository.save(transfer);
        FinancialLogger.info("pix.state.changed", Map.of("endToEndId", transfer.getEndToEndId(),
                "from", current, "to", next));

        pixEventRepository.markApplied(cmd.eventId());
        FinancialLogger.info("pix.webhook.processed", Map.of("eventId", cmd.eventId(),
                "endToEndId", cmd.endToEndId(), "finalState", next));
    }
}
