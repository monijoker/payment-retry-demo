package demo.payments;

/** Remote payment provider. */
public interface PaymentGateway {
    PaymentResult charge(PaymentRequest request);
}
