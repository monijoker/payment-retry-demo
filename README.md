# payment-retry-demo

Demo of retry with exponential backoff and circuit breaker for a payment client.

Small playground, not a library.

## How it works

- `RetryingPaymentClient` retries retryable `PaymentException`s with
  exponential backoff, capped at `maxDelay`. Non-retryable errors (e.g. card
  declined) are thrown right away.
- `ResilientPaymentClient` wraps the retrying client in a Resilience4j
  circuit breaker. Only retryable failures count towards the failure rate.
- Each request carries an idempotency key, so the provider can deduplicate a
  charge that was retried after a timeout.

Retry sits *inside* the breaker: one `charge()` call is one breaker call, no
matter how many retries happened under it. The other way around (breaker
inside retry) the retries would hammer an open breaker.

## Run

Requires Java 17+ and Maven.

    mvn -q compile exec:java -Dexec.mainClass=demo.payments.App

The optional argument is the failure rate of the fake gateway (default 0.7):

    mvn -q compile exec:java -Dexec.mainClass=demo.payments.App -Dexec.args="0.9"

With a high failure rate the breaker goes to `OPEN` after a few calls and the
rest of the charges fail fast.

## Not done

- no tests yet
- retry and breaker settings are hardcoded
- no metrics / events
