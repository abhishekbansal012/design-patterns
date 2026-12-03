# Strategy Pattern

**Category:** Behavioral | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Define a family of interchangeable algorithms, put each one in its own class behind a common interface, and let the caller choose or swap the algorithm at runtime.

## Problem

A checkout has to support several payment methods: credit card, PayPal, and later UPI, wallets and more. Putting them all in one method means an `if`/`else` chain that grows with every new method, mixes unrelated code (card validation, PayPal redirects) in one class, and makes each method hard to test on its own.

## Solution

Create a `PaymentStrategy` interface with one `pay(amount)` method, and one class per payment method. The checkout (the *context*) holds a `PaymentStrategy` and calls `pay()` without knowing which implementation it has. The caller chooses the strategy and can replace it at any time.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Strategy | Common interface for all algorithms | `PaymentStrategy` (`pay(int amount)`) |
| Concrete strategies | One algorithm each | `CreditCardPayment`, `PayPalPayment` |
| Context | Holds a strategy and delegates the work to it | `PaymentContext` (`setPaymentStrategy`, `executePayment`) |
| Client | Chooses the strategy and gives it to the context | `StrategyPatternExample` |

## Example in this repo

```java
PaymentContext context = new PaymentContext();

context.setPaymentStrategy(new CreditCardPayment());
context.executePayment(100);

context.setPaymentStrategy(new PayPalPayment());   // swapped at runtime
context.executePayment(200);
```

`PaymentContext.executePayment` contains no `if` statements. It calls `paymentStrategy.pay(amount)`, and the object that was set decides what happens. Adding UPI means adding a `UPIPayment` class. `PaymentContext` doesn't change.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.behavioral.strategy.StrategyPatternExample
```

Expected output:

```
Paid $100 using Credit Card.
Paid $200 using PayPal.
```

## When to use

- There are several ways to do the same task, and the choice is made at runtime: payment methods, sorting orders, discount rules, shipping-cost calculations, compression formats, retry policies.
- A class has a growing `if`/`switch` that picks between algorithms.
- You want to test each algorithm on its own.

## When not to use

- There are only two simple variants that never change. An `if` is clearer.
- Clients shouldn't have to know the options. Then they need a factory or configuration to choose for them.

## Lambdas as strategies

If the strategy interface has a single method, it is a functional interface, and small strategies can be lambdas instead of classes:

```java
context.setPaymentStrategy(amount -> System.out.println("Paid " + amount + " using UPI."));
```

## Real-world examples

- `java.util.Comparator`, passed to `Collections.sort(list, comparator)` or `list.sort(comparator)`.
- `java.util.concurrent.RejectedExecutionHandler` decides what a `ThreadPoolExecutor` does when it's full (`AbortPolicy`, `CallerRunsPolicy`, ...).
- Spring Security's `PasswordEncoder` implementations (`BCryptPasswordEncoder`, `Argon2PasswordEncoder`).
- Spring Retry's `BackOffPolicy` (`FixedBackOffPolicy`, `ExponentialBackOffPolicy`) decides how long to wait between retries.
