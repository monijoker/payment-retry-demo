package demo.payments;

import java.math.BigDecimal;

/**
 * A single charge. The idempotency key must stay the same across retries of
 * the same charge, otherwise the provider may charge twice.
 */
public record PaymentRequest(String idempotencyKey, String accountId, BigDecimal amount, String currency) {
}
