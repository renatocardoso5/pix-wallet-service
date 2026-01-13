package org.com.br.enterprise.pixwallet;

import org.com.br.enterprise.pixwallet.domain.model.LedgerEntry;
import org.com.br.enterprise.pixwallet.domain.model.Money;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class LedgerEntryTest {

    @Test
    void debit_entry_should_be_negative() {
        LedgerEntry entry = new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(),
                LedgerDirection.DEBIT, Money.ofCents(1_000), LedgerOperation.WITHDRAW,
                "ref", LocalDateTime.now()
        );

        long signedCents = entry.direction() == LedgerDirection.DEBIT
                ? -entry.amount().toCents()
                : entry.amount().toCents();

        assertThat(signedCents).isEqualTo(-1000);
    }

    @Test
    void credit_entry_should_be_positive() {
        LedgerEntry entry = new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(),
                LedgerDirection.CREDIT, Money.ofCents(1_000), LedgerOperation.DEPOSIT,
                "ref", LocalDateTime.now()
        );

        long signedCents = entry.direction() == LedgerDirection.DEBIT
                ? -entry.amount().toCents()
                : entry.amount().toCents();

        assertThat(signedCents).isEqualTo(1000);
    }
}
