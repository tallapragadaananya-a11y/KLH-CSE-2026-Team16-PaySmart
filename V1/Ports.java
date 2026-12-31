package com.paysmart.ports;

import com.paysmart.domain.ids.Ids.*;
import com.paysmart.domain.model.Transaction;
import com.paysmart.domain.value.Money;
import com.paysmart.domain.value.Results.*;
import java.util.List;
import java.util.Optional;

public final class Ports {
    private Ports() {}

    public interface Repository<T, ID> {
        void save(T item);
        Optional<T> findById(ID id);
        List<T> findAll();
    }

    public interface BankGateway {
        boolean verifyAccount(BankAccountId accountId);
    }

    public interface NotificationChannel {
        DeliveryResult send(UserId userId, String message);
    }

    public interface PaymentMethod {
        boolean canPay(Money amount);
        PaymentResult pay(Money amount);
    }

    public interface TransferValidator {
        ValidationResult validate(TransferRequest request);
    }

    public interface FraudRule {
        boolean isSuspicious(Transaction transaction);
    }

    public interface UserBlocker {
        boolean blockUser(UserId userId, String reason);
    }

    public interface TransactionViewer {
        List<Transaction> viewAllTransactions();
    }

    public record TransferRequest(
            UserId senderId,
            UserId receiverId,
            Money amount,
            IdempotencyKey idempotencyKey
    ) {}
}