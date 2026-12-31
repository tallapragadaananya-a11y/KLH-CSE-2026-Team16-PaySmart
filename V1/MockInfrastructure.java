package com.paysmart.adapters;

import com.paysmart.domain.ids.Ids.BankAccountId;
import com.paysmart.domain.ids.Ids.UserId;
import com.paysmart.domain.value.Results.DeliveryResult;
import com.paysmart.ports.Ports.BankGateway;
import com.paysmart.ports.Ports.NotificationChannel;

public final class MockInfrastructure {
    private MockInfrastructure() {}

    public static class MockBankGateway implements BankGateway {
        @Override
        public boolean verifyAccount(BankAccountId accountId) {
            return true;
        }
    }

    public static class SmsNotificationChannel implements NotificationChannel {
        @Override
        public DeliveryResult send(UserId userId, String message) {
            String safeMsg = message.length() > 160 ? message.substring(0, 157) + "..." : message;
            System.out.println("[SMS -> " + userId.value() + "] " + safeMsg);
            return new DeliveryResult.Delivered("SMS");
        }
    }

    public static class EmailNotificationChannel implements NotificationChannel {
        @Override
        public DeliveryResult send(UserId userId, String message) {
            System.out.println("[EMAIL -> " + userId.value() + "] " + message);
            return new DeliveryResult.Delivered("EMAIL");
        }
    }
}