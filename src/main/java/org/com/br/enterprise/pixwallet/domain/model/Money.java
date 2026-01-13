package org.com.br.enterprise.pixwallet.domain.model;

public final class Money {

    private final long cents;

    private Money(long cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Money cannot be negative");
        }
        this.cents = cents;
    }

    public static Money ofCents(long cents) {
        return new Money(cents);
    }

    public long toCents() {
        return cents;
    }

    public Money add(Money other) {
        return new Money(this.cents + other.cents);
    }

    public Money subtract(Money other) {
        if (this.cents < other.cents) {
            throw new IllegalStateException("Insufficient funds");
        }
        return new Money(this.cents - other.cents);
    }
}
