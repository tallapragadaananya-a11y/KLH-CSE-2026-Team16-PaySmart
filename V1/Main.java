package com.paysmart;

import com.paysmart.adapters.InMemoryRepositories.InMemoryRepository;
import com.paysmart.adapters.MockInfrastructure.*;
import com.paysmart.domain.ids.Ids.*;
import com.paysmart.domain.model.*;
import com.paysmart.domain.value.Money;
import com.paysmart.domain.value.Results.PaymentResult;
import com.paysmart.patterns.PaymentStrategies.UpiPayment;
import com.paysmart.patterns.TransferValidators.*;
import com.paysmart.ports.Ports.*;
import com.paysmart.service.TransferService;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Composition root: wire adapters into domain ports
        Repository<User, UserId> userRepo = new InMemoryRepository<>(User::getUserId);
        Repository<Wallet, WalletId> walletRepo = new InMemoryRepository<>(Wallet::getWalletId);
        Repository<Transaction, TransactionId> txnRepo = new InMemoryRepository<>(Transaction::id);

        UserId ananyaId = new UserId("U101");
        WalletId ananyaWalletId = new WalletId("W101");
        UserId devikaId = new UserId("U102");
        WalletId devikaWalletId = new WalletId("W102");

        userRepo.save(new User(ananyaId, "Ananya", "ananya@paysmart.in", "9876543210", "hash1", ananyaWalletId));
        userRepo.save(new User(devikaId, "Devika", "devika@paysmart.in", "9876543211", "hash2", devikaWalletId));
        walletRepo.save(new Wallet(ananyaWalletId, ananyaId, Money.ofRupees(5000)));
        walletRepo.save(new Wallet(devikaWalletId, devikaId, Money.ofRupees(1000)));

        TransferService transferService = new TransferService(
                userRepo,
                walletRepo,
                txnRepo,
                List.of(
                        new SelfTransferValidator(),
                        new ActiveUserValidator(userRepo),
                        new BalanceValidator(userRepo, walletRepo)
                ),
                List.of(new SmsNotificationChannel(), new EmailNotificationChannel())
        );

        Transaction txn = transferService.transfer(new TransferRequest(
                ananyaId,
                devikaId,
                Money.ofRupees(750),
                new IdempotencyKey("KEY-001")
        ));

        System.out.println("Completed: " + txn.id().value() + " | Amount: " + txn.amount());
        System.out.println("Ananya Balance: " + walletRepo.findById(ananyaWalletId).orElseThrow().getBalance());
        System.out.println("Devika Balance: " + walletRepo.findById(devikaWalletId).orElseThrow().getBalance());

        // Strategy pattern demo
        PaymentMethod upi = new UpiPayment("ananya@okaxis");
        PaymentResult payResult = upi.pay(Money.ofRupees(250));
        String msg = switch (payResult) {
            case PaymentResult.Success s -> "UPI Success: " + s.transactionId().value();
            case PaymentResult.Failure f -> "UPI Failed: " + f.reason();
            case PaymentResult.Pending p -> "UPI Pending: " + p.paymentId().value();
        };
        System.out.println(msg);
    }
}