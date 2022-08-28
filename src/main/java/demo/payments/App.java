package demo.payments;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Runs a few charges against a fake gateway that fails most of the time. */
public class App {
    public static void main(String[] args) {
        double failureRate = args.length > 0 ? Double.parseDouble(args[0]) : 0.7;

        PaymentGateway gateway = new FlakyGateway(failureRate);
        RetryingPaymentClient retrying = new RetryingPaymentClient(
                gateway, 3, Duration.ofMillis(100), Duration.ofSeconds(2));
        ResilientPaymentClient client = new ResilientPaymentClient(retrying);

        for (int i = 1; i <= 20; i++) {
            PaymentRequest request = new PaymentRequest(
                    UUID.randomUUID().toString(), "acc-42", new BigDecimal("19.99"), "EUR");
            try {
                PaymentResult result = client.charge(request);
                System.out.printf("#%02d ok      %-12s breaker=%s%n", i, result.transactionId(), client.state());
            } catch (PaymentException e) {
                System.out.printf("#%02d failed  %s, breaker=%s%n", i, e.getMessage(), client.state());
            }
        }
    }

    /** Fails with a retryable error with the given probability. */
    static class FlakyGateway implements PaymentGateway {
        private final double failureRate;

        FlakyGateway(double failureRate) {
            this.failureRate = failureRate;
        }

        @Override
        public PaymentResult charge(PaymentRequest request) {
            if (ThreadLocalRandom.current().nextDouble() < failureRate) {
                throw new PaymentException("gateway timeout", true);
            }
            return new PaymentResult("tx-" + request.idempotencyKey().substring(0, 8), "CAPTURED");
        }
    }
}
