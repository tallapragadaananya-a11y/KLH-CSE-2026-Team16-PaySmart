package com.paysmart.domain.ids;

import java.util.Objects;

public final class Ids {
    private Ids() {}

    private static String requireNonBlank(String value, String label) {
        Objects.requireNonNull(value, label + " cannot be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank");
        }
        return trimmed;
    }

    public record UserId(String value) {
        public UserId { value = requireNonBlank(value, "UserId"); }
    }

    public record WalletId(String value) {
        public WalletId { value = requireNonBlank(value, "WalletId"); }
    }

    public record BankAccountId(String value) {
        public BankAccountId { value = requireNonBlank(value, "BankAccountId"); }
    }

    public record TransactionId(String value) {
        public TransactionId { value = requireNonBlank(value, "TransactionId"); }
    }

    public record PaymentId(String value) {
        public PaymentId { value = requireNonBlank(value, "PaymentId"); }
    }

    public record RefundId(String value) {
        public RefundId { value = requireNonBlank(value, "RefundId"); }
    }

    public record BeneficiaryId(String value) {
        public BeneficiaryId { value = requireNonBlank(value, "BeneficiaryId"); }
    }

    public record MerchantId(String value) {
        public MerchantId { value = requireNonBlank(value, "MerchantId"); }
    }

    public record AdminId(String value) {
        public AdminId { value = requireNonBlank(value, "AdminId"); }
    }

    public record IdempotencyKey(String value) {
        public IdempotencyKey { value = requireNonBlank(value, "IdempotencyKey"); }
    }
}