package org.com.br.enterprise.pixwallet.domain.model;

import java.util.UUID;

public class WalletBalance {

    private final UUID walletId;
    private Money balance;

    public WalletBalance(UUID walletId, Money balance) {
        this.walletId = walletId;
        this.balance = balance;
    }

    public void credit(Money amount) {
        this.balance = this.balance.add(amount);
    }

    public void debit(Money amount) {
        this.balance = this.balance.subtract(amount);
    }

    public Money getBalance() {
        return balance;
    }

    public UUID getWalletId() {
        return walletId;
    }
}
