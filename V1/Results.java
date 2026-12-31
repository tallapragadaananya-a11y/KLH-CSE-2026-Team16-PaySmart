package com.paysmart.domain.value;

import com.paysmart.domain.ids.Ids.PaymentId;
import com.paysmart.domain.ids.Ids.TransactionId;

public final class Results {
    private Results() {}

    public sealed interface PaymentResult permits PaymentResult.Success, PaymentResult.Failure, PaymentResult.Pending {
        record Success(TransactionId transactionId) implements PaymentResult {}
        record Failure(String reason) implements PaymentResult {}
        record Pending(PaymentId paymentId) implements PaymentResult {}
    }

    public sealed interface ValidationResult permits ValidationResult.Valid, ValidationResult.Invalid {
        record Valid() implements ValidationResult {}
        record Invalid(String reason) implements ValidationResult {}
    }

    public sealed interface DeliveryResult permits DeliveryResult.Delivered, DeliveryResult.Failed {
        record Delivered(String channel) implements DeliveryResult {}
        record Failed(String channel, String reason) implements DeliveryResult {}
    }
}