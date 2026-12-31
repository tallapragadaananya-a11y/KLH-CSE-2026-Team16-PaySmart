package com.paysmart.patterns;

import com.paysmart.domain.ids.Ids.TransactionId;
import com.paysmart.domain.model.Wallet;
import com.paysmart.domain.value.Money;
import com.paysmart.domain.value.Results.PaymentResult;
import com.paysmart.ports.Ports.PaymentMethod;
import java.util.UUID;

public final class PaymentStrategies {
    private PaymentStrategies() {}

    public static class WalletPayment implements PaymentMethod {
        private final Wallet wallet;

        public WalletPayment(Wallet wallet) {
            this.wallet = wallet;
        }

        @Override
        public boolean canPay(Money amount) {
            return wallet.getBalance().isGreaterThanOrEqual(amount);
        }

        @Override
        public PaymentResult pay(Money amount) {
            if (!canPay(amount)) {
                return new PaymentResult.Failure("Insufficient wallet balance");
            }
            wallet.debit(amount);
            return new PaymentResult.Success(new TransactionId("TXN-" + UUID.randomUUID()));
        }
    }

    public static class UpiPayment implements PaymentMethod {
        private final String upiId;

        public UpiPayment(String upiId) {
            this.upiId = upiId;
        }

        @Override
        public boolean canPay(Money amount) {
            return amount.isPositive() && upiId.contains("@");
        }

        @Override
        public PaymentResult pay(Money amount) {
            if (!canPay(amount)) {
                return new PaymentResult.Failure("Invalid UPI ID or amount");
            }
            return new PaymentResult.Success(new TransactionId("UPI-" + UUID.randomUUID()));
        }
    }
}