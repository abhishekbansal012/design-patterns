# Facade Pattern

**Category:** Structural | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Give clients one simple entry point to a group of classes that would otherwise have to be called in the right order, with the right checks, every time.

## Problem

Placing an order involves four services: check stock, take payment, ship, and send a confirmation. They must be called in that order, and each step depends on the previous one succeeding. If every caller (the web controller, the mobile API, a batch job) repeats this sequence, the logic is duplicated, callers depend on all four services, and a change to the workflow means editing every caller.

## Solution

Create a facade class with one high-level method, `placeOrder(...)`, that runs the whole workflow. Clients call the facade, and only the facade knows about the individual services.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Facade | One simple method that coordinates the subsystem | `OrderFacade` (`placeOrder(productId, customerId, amount)`) |
| Subsystem classes | Do the real work. They don't know the facade exists. | `InventoryService`, `PaymentService`, `ShippingService`, `NotificationService` |
| Client | Calls only the facade | `FacadePatternEcommerce` |

## Example in this repo

`OrderFacade.placeOrder` runs this flow:

1. `InventoryService.checkStock(productId)`. If the product is out of stock, stop.
2. `PaymentService.processPayment(customerId, amount)`. If payment fails, stop.
3. `ShippingService.shipOrder(productId, customerId)`.
4. `NotificationService.sendOrderConfirmation(customerId)`.

The client makes one call: `orderFacade.placeOrder("P12345", "C56789", 2999.50)`. In this demo every service reports success.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.structural.facade.FacadePatternEcommerce
```

Expected output:

```
Placing order for customer: C56789
Checking stock for product: P12345
Processing payment of ₹2999.5 for customer: C56789
Shipping order for product: P12345 to customer: C56789
Sending order confirmation to customer: C56789
Order placed successfully!
```

## When to use

- A common task requires calling several classes in a specific sequence.
- You want to give most clients a simple API while still allowing advanced clients to use the subsystem directly.
- You want to separate layers, for example a service layer that hides repositories and external clients from controllers.

## When not to use

- The facade would only forward one call to one class. That adds a layer without simplifying anything.
- The facade keeps growing until it knows about everything in the system (a "god object"). Split it by use case instead.

## Facade does not lock the subsystem

The subsystem classes are still public. A client that needs finer control can call `PaymentService` directly. The facade is a convenience, not a security boundary.

## Real-world examples

- An application "service layer" class such as `OrderService.checkout()` that coordinates repositories, payment clients and messaging.
- Spring's `JdbcTemplate` hides connection handling, statement creation, exception translation and cleanup behind methods like `query(...)`.
- SLF4J, the *Simple Logging Facade for Java*, gives one small API (`LoggerFactory.getLogger(...)`, `log.info(...)`) over logging frameworks such as Logback and Log4j.
- AWS SDK high-level clients, such as the S3 Transfer Manager, which hides multipart uploads, retries and parallel parts behind one `upload` call.
