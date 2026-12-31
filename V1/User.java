package com.paysmart.domain.model;

import com.paysmart.domain.contracts.AbstractAccount;
import com.paysmart.domain.enums.Enums.AccountStatus;
import com.paysmart.domain.ids.Ids.UserId;
import com.paysmart.domain.ids.Ids.WalletId;
import java.util.Objects;

public class User extends AbstractAccount {
    private final UserId userId;
    private final String phoneNumber;
    private final WalletId walletId;

    public User(UserId userId, String name, String email, String phoneNumber, String passwordHash, WalletId walletId) {
        super(name, email, passwordHash);
        this.userId = Objects.requireNonNull(userId);
        this.phoneNumber = Objects.requireNonNull(phoneNumber);
        this.walletId = Objects.requireNonNull(walletId);
    }

    public UserId getUserId() { return userId; }
    public String getPhoneNumber() { return phoneNumber; }
    public WalletId getWalletId() { return walletId; }

    public void block() { setStatus(AccountStatus.BLOCKED); }
}