package com.paysmart.domain.value;

import java.util.Currency;
import java.util.Objects;

/**
 * Immutable currency-aware monetary value stored in minor units (paise).
 * @inv paise >= 0 for standard wallet amounts; currency is never null.
 */
public record Money(long paise, Currency currency) implements Comparable<Money> {
    public static final Currency INR = Currency.getInstance("INR");

    public Money {
        Objects.requireNonNull(currency, "Currency cannot be null");
        if (paise < 0) {
            throw new IllegalArgumentException("Money cannot be negative: " + paise);
        }
    }

    public static Money ofRupees(long rupees) {
        return new Money(Math.multiplyExact(rupees, 100L), INR);
    }

    public static Money ofPaise(long paise) {
        return new Money(paise, INR);
    }

    public static Money zero() {
        return new Money(0L, INR);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(this.paise, other.paise), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        if (this.paise < other.paise) {
            throw new IllegalArgumentException("Insufficient amount for subtraction");
        }
        return new Money(this.paise - other.paise, this.currency);
    }

    public boolean isPositive() {
        return this.paise > 0;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        requireSameCurrency(other);
        return this.paise >= other.paise;
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "Other money cannot be null");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(this.paise, other.paise);
    }

    @Override
    public String toString() {
        return String.format("%s %.2f", currency.getCurrencyCode(), paise / 100.0);
    }
}