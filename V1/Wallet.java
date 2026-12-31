package com.paysmart.domain.model;

import com.paysmart.domain.enums.Enums.WalletState;
import com.paysmart.domain.ids.Ids.UserId;
import com.paysmart.domain.ids.Ids.WalletId;
import com.paysmart.domain.value.Money;
import java.util.Objects;

/**
 * @inv balance >= 0; currency never changes; belongs to one valid User.
 */
public class Wallet {
    private final WalletId walletId;
    private final UserId ownerId;
    private Money balance;
    private WalletState state;

    public Wallet(WalletId walletId, UserId ownerId, Money initialBalance) {
        this.walletId = Objects.requireNonNull(walletId);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.balance = Objects.requireNonNull(initialBalance);
        this.state = WalletState.ACTIVE;
    }

    /**
     * @pre amount.isPositive() && state == WalletState.ACTIVE
     * @post balance == old(balance) + amount
     * @inv balance >= 0
     */
    public void credit(Money amount) {
        requireActive();
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        Money before = this.balance;
        this.balance = this.balance.plus(amount);
        assert this.balance.equals(before.plus(amount)) : "Postcondition failed: credit mismatch";
    }

    /**
     * @pre amount.isPositive() && state == WalletState.ACTIVE && balance >= amount
     * @post balance == old(balance) - amount
     * @inv balance >= 0
     */
    public void debit(Money amount) {
        requireActive();
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        if (!this.balance.isGreaterThanOrEqual(amount)) {
            throw new IllegalStateException("Insufficient wallet balance");
        }
        Money before = this.balance;
        this.balance = this.balance.minus(amount);
        assert this.balance.equals(before.minus(amount)) : "Postcondition failed: debit mismatch";
    }

    private void requireActive() {
        if (this.state != WalletState.ACTIVE) {
            throw new IllegalStateException("Wallet is not ACTIVE: " + this.state);
        }
    }

    public void freeze() { this.state = WalletState.FROZEN; }
    public void close() { this.state = WalletState.CLOSED; }

    public WalletId getWalletId() { return walletId; }
    public UserId getOwnerId() { return ownerId; }
    public Money getBalance() { return balance; }
    public WalletState getState() { return state; }
}