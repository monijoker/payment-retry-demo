package demo.payments;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;

import java.time.Duration;

/**
 * Retry inside a circuit breaker. When the provider keeps failing the breaker
 * opens and calls fail fast instead of piling up more retries.
 */
public class ResilientPaymentClient {
    private final RetryingPaymentClient retrying;
    private final CircuitBreaker circuitBreaker;

    public ResilientPaymentClient(RetryingPaymentClient retrying) {
        this.retrying = retrying;
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(5))
                .permittedNumberOfCallsInHalfOpenState(2)
                // a declined card is not a provider problem, don't count it
                .recordException(e -> e instanceof PaymentException pe && pe.isRetryable())
                .build();
        this.circuitBreaker = CircuitBreaker.of("payment-gateway", config);
    }

    public PaymentResult charge(PaymentRequest request) {
        try {
            return circuitBreaker.executeSupplier(() -> retrying.charge(request));
        } catch (CallNotPermittedException e) {
            // retryable for the caller: worth trying again once the breaker half-opens
            throw new PaymentException("circuit breaker is open, payment provider unavailable", true);
        }
    }

    public CircuitBreaker.State state() {
        return circuitBreaker.getState();
    }
}
