package demo.payments;

/**
 * Remote payment provider. Implementations should throw {@link PaymentException}
 * with {@code retryable = true} for timeouts and 5xx-like errors only.
 */
public interface PaymentGateway {
    PaymentResult charge(PaymentRequest request);
}
