package com.paysmart.domain.model;

import com.paysmart.domain.enums.Enums.BankVerificationStatus;
import com.paysmart.domain.ids.Ids.BankAccountId;
import com.paysmart.domain.ids.Ids.UserId;
import java.util.Objects;

public class BankAccount {
    private final BankAccountId accountId;
    private final UserId ownerId;
    private final String maskedAccountNumber;
    private final String ifscCode;
    private BankVerificationStatus status;

    public BankAccount(BankAccountId accountId, UserId ownerId, String accountNumber, String ifscCode) {
        this.accountId = Objects.requireNonNull(accountId);
        this.ownerId = Objects.requireNonNull(ownerId);
        if (accountNumber == null || accountNumber.length() < 4) {
            throw new IllegalArgumentException("Invalid account number");
        }
        if (ifscCode == null || !ifscCode.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
            throw new IllegalArgumentException("Invalid IFSC code");
        }
        this.maskedAccountNumber = "XXXX-" + accountNumber.substring(accountNumber.length() - 4);
        this.ifscCode = ifscCode;
        this.status = BankVerificationStatus.LINKED_UNVERIFIED;
    }

    public void markVerified() {
        if (this.status != BankVerificationStatus.LINKED_UNVERIFIED) {
            throw new IllegalStateException("Can only verify a LINKED_UNVERIFIED account");
        }
        this.status = BankVerificationStatus.VERIFIED;
    }

    public void unlink() {
        this.status = BankVerificationStatus.UNLINKED;
    }

    public boolean isVerified() {
        return this.status == BankVerificationStatus.VERIFIED;
    }

    public BankAccountId getAccountId() { return accountId; }
    public UserId getOwnerId() { return ownerId; }
    public String getMaskedAccountNumber() { return maskedAccountNumber; }
    public String getIfscCode() { return ifscCode; }
    public BankVerificationStatus getStatus() { return status; }
}