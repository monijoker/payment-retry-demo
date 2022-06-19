package demo.payments;

import java.math.BigDecimal;

public record PaymentRequest(String idempotencyKey, String accountId, BigDecimal amount, String currency) {
}
