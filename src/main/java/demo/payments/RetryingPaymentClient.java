package demo.payments;

import java.time.Duration;

/**
 * Calls the gateway and retries transient failures with exponential backoff.
 */
public class RetryingPaymentClient {
    private final PaymentGateway gateway;
    private final int maxAttempts;
    private final Duration baseDelay;
    private final Duration maxDelay;

    public RetryingPaymentClient(PaymentGateway gateway, int maxAttempts, Duration baseDelay, Duration maxDelay) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be >= 1");
        }
        this.gateway = gateway;
        this.maxAttempts = maxAttempts;
        this.baseDelay = baseDelay;
        this.maxDelay = maxDelay;
    }

    public PaymentResult charge(PaymentRequest request) {
        PaymentException last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return gateway.charge(request);
            } catch (PaymentException e) {
                if (!e.isRetryable()) {
                    throw e;
                }
                last = e;
                if (attempt < maxAttempts) {
                    sleep(backoff(attempt));
                }
            }
        }
        throw last;
    }

    long backoff(int attempt) {
        long delay = baseDelay.toMillis() << attempt;
        return Math.min(delay, maxDelay.toMillis());
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PaymentException("interrupted while waiting to retry", false);
        }
    }
}
