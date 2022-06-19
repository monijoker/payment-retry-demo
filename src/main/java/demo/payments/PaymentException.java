package demo.payments;

/** Thrown when a charge fails. */
public class PaymentException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final boolean retryable;

    public PaymentException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
