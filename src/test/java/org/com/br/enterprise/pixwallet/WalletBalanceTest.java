package org.com.br.enterprise.pixwallet;

import org.com.br.enterprise.pixwallet.domain.model.Money;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class WalletBalanceTest {

    @Test
    void debit_should_reduce_balance() {
        WalletBalance balance = new WalletBalance(UUID.randomUUID(), Money.ofCents(10000));

        balance.debit(Money.ofCents(3000));

        assertThat(balance.getBalance().toCents()).isEqualTo(7000);
    }

    @Test
    void credit_should_increase_balance() {
        WalletBalance balance = new WalletBalance(UUID.randomUUID(), Money.ofCents(5000));

        balance.credit(Money.ofCents(2_000));

        assertThat(balance.getBalance().toCents()).isEqualTo(7000);
    }

    @Test
    void cannot_debit_more_than_balance() {
        WalletBalance balance = new WalletBalance(UUID.randomUUID(), Money.ofCents(1000));

        assertThatThrownBy(() -> balance.debit(Money.ofCents(2000)))
                .isInstanceOf(IllegalStateException.class);
    }
}
