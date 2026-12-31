package com.paysmart.service;

import com.paysmart.domain.enums.Enums.TransactionStatus;
import com.paysmart.domain.ids.Ids.*;
import com.paysmart.domain.model.Transaction;
import com.paysmart.domain.model.User;
import com.paysmart.domain.model.Wallet;
import com.paysmart.domain.value.Results.ValidationResult;
import com.paysmart.ports.Ports.*;
import java.time.Instant;
import java.util.*;

public class TransferService {
    private final Repository<User, UserId> userRepo;
    private final Repository<Wallet, WalletId> walletRepo;
    private final Repository<Transaction, TransactionId> txnRepo;
    private final List<TransferValidator> validators;
    private final List<NotificationChannel> notificationChannels;
    private final Set<IdempotencyKey> processedKeys = new HashSet<>();

    public TransferService(
            Repository<User, UserId> userRepo,
            Repository<Wallet, WalletId> walletRepo,
            Repository<Transaction, TransactionId> txnRepo,
            List<TransferValidator> validators,
            List<NotificationChannel> notificationChannels) {
        this.userRepo = userRepo;
        this.walletRepo = walletRepo;
        this.txnRepo = txnRepo;
        this.validators = List.copyOf(validators);
        this.notificationChannels = List.copyOf(notificationChannels);
    }

    public Transaction transfer(TransferRequest request) {
        if (processedKeys.contains(request.idempotencyKey())) {
            throw new IllegalStateException("Duplicate transfer request: " + request.idempotencyKey().value());
        }

        for (TransferValidator validator : validators) {
            ValidationResult result = validator.validate(request);
            if (result instanceof ValidationResult.Invalid inv) {
                throw new IllegalArgumentException("Transfer rejected: " + inv.reason());
            }
        }

        User sender = userRepo.findById(request.senderId()).orElseThrow();
        User receiver = userRepo.findById(request.receiverId()).orElseThrow();
        Wallet senderWallet = walletRepo.findById(sender.getWalletId()).orElseThrow();
        Wallet receiverWallet = walletRepo.findById(receiver.getWalletId()).orElseThrow();

        senderWallet.debit(request.amount());
        receiverWallet.credit(request.amount());

        Transaction txn = new Transaction.WalletTransfer(
                new TransactionId("TXN-" + UUID.randomUUID()),
                senderWallet.getWalletId(),
                receiverWallet.getWalletId(),
                request.amount(),
                Instant.now(),
                TransactionStatus.SUCCESSFUL
        );

        txnRepo.save(txn);
        processedKeys.add(request.idempotencyKey());

        notifySafely(request.senderId(), "Sent " + request.amount() + " to " + request.receiverId().value());
        notifySafely(request.receiverId(), "Received " + request.amount() + " from " + request.senderId().value());
        return txn;
    }

    private void notifySafely(UserId userId, String message) {
        for (NotificationChannel channel : notificationChannels) {
            try {
                channel.send(userId, message);
            } catch (RuntimeException ignored) {
                // Notification failures never roll back a completed transaction.
            }
        }
    }
}