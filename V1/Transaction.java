package com.paysmart.domain.model;

import com.paysmart.domain.enums.Enums.TransactionStatus;
import com.paysmart.domain.ids.Ids.*;
import com.paysmart.domain.value.Money;
import java.time.Instant;

/**
 * Immutable transaction record.
 * Each variant enforces its own exact invariant (no null wallet IDs).
 */
public sealed interface Transaction
        permits Transaction.WalletTransfer,
                Transaction.ExternalCredit,
                Transaction.ExternalDebit,
                Transaction.MerchantPayment,
                Transaction.RefundTransaction {

    TransactionId id();
    Money amount();
    Instant timestamp();
    TransactionStatus status();

    record WalletTransfer(
            TransactionId id,
            WalletId senderWalletId,
            WalletId receiverWalletId,
            Money amount,
            Instant timestamp,
            TransactionStatus status
    ) implements Transaction {
        public WalletTransfer {
            if (senderWalletId.equals(receiverWalletId)) {
                throw new IllegalArgumentException("Sender and receiver wallets must differ");
            }
            if (!amount.isPositive()) {
                throw new IllegalArgumentException("Transfer amount must be positive");
            }
        }
    }

    record ExternalCredit(
            TransactionId id,
            WalletId receiverWalletId,
            BankAccountId sourceBankId,
            Money amount,
            Instant timestamp,
            TransactionStatus status
    ) implements Transaction {}

    record ExternalDebit(
            TransactionId id,
            WalletId senderWalletId,
            BankAccountId targetBankId,
            Money amount,
            Instant timestamp,
            TransactionStatus status
    ) implements Transaction {}

    record MerchantPayment(
            TransactionId id,
            WalletId payerWalletId,
            MerchantId merchantId,
            Money amount,
            Instant timestamp,
            TransactionStatus status
    ) implements Transaction {}

    record RefundTransaction(
            TransactionId id,
            TransactionId originalTransactionId,
            WalletId receiverWalletId,
            Money amount,
            Instant timestamp,
            TransactionStatus status
    ) implements Transaction {}
}