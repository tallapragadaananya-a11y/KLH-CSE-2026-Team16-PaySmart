package com.paysmart.domain.enums;

public final class Enums {
    private Enums() {}

    public enum AccountStatus { ACTIVE, INACTIVE, BLOCKED }
    public enum WalletState { ACTIVE, FROZEN, CLOSED }
    public enum BankVerificationStatus { LINKED_UNVERIFIED, VERIFIED, UNLINKED }
    public enum TransactionStatus { PENDING, SUCCESSFUL, FAILED, CANCELLED }
    public enum RefundStatus { REQUESTED, PROCESSING, COMPLETED, REJECTED }
    public enum AdminRole { SUPER_ADMIN, COMPLIANCE_OFFICER, SUPPORT_ADMIN }
}