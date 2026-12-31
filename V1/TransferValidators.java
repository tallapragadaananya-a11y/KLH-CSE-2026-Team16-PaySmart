package com.paysmart.patterns;

import com.paysmart.domain.enums.Enums.AccountStatus;
import com.paysmart.domain.ids.Ids.UserId;
import com.paysmart.domain.ids.Ids.WalletId;
import com.paysmart.domain.model.User;
import com.paysmart.domain.model.Wallet;
import com.paysmart.domain.value.Results.ValidationResult;
import com.paysmart.ports.Ports.Repository;
import com.paysmart.ports.Ports.TransferRequest;
import com.paysmart.ports.Ports.TransferValidator;

public final class TransferValidators {
    private TransferValidators() {}

    public static class SelfTransferValidator implements TransferValidator {
        @Override
        public ValidationResult validate(TransferRequest request) {
            if (request.senderId().equals(request.receiverId())) {
                return new ValidationResult.Invalid("Cannot transfer to self");
            }
            return new ValidationResult.Valid();
        }
    }

    public static class ActiveUserValidator implements TransferValidator {
        private final Repository<User, UserId> userRepo;

        public ActiveUserValidator(Repository<User, UserId> userRepo) {
            this.userRepo = userRepo;
        }

        @Override
        public ValidationResult validate(TransferRequest request) {
            User sender = userRepo.findById(request.senderId()).orElse(null);
            User receiver = userRepo.findById(request.receiverId()).orElse(null);
            if (sender == null || receiver == null) {
                return new ValidationResult.Invalid("Sender or receiver not found");
            }
            if (sender.getStatus() != AccountStatus.ACTIVE) {
                return new ValidationResult.Invalid("Sender account is not ACTIVE");
            }
            if (receiver.getStatus() != AccountStatus.ACTIVE) {
                return new ValidationResult.Invalid("Receiver account is not ACTIVE");
            }
            return new ValidationResult.Valid();
        }
    }

    public static class BalanceValidator implements TransferValidator {
        private final Repository<User, UserId> userRepo;
        private final Repository<Wallet, WalletId> walletRepo;

        public BalanceValidator(Repository<User, UserId> userRepo, Repository<Wallet, WalletId> walletRepo) {
            this.userRepo = userRepo;
            this.walletRepo = walletRepo;
        }

        @Override
        public ValidationResult validate(TransferRequest request) {
            User sender = userRepo.findById(request.senderId()).orElse(null);
            if (sender == null) return new ValidationResult.Invalid("Sender not found");
            Wallet wallet = walletRepo.findById(sender.getWalletId()).orElse(null);
            if (wallet == null || !wallet.getBalance().isGreaterThanOrEqual(request.amount())) {
                return new ValidationResult.Invalid("Insufficient balance");
            }
            return new ValidationResult.Valid();
        }
    }
}