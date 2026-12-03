# Facade: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Facade gives one simple method in front of a group of classes that would otherwise have to be coordinated by every caller.
- **Category:** Structural.
- **Everyday analogy:** a restaurant waiter. You order once, and the waiter coordinates the kitchen, bar and billing.
- **Problem it solves:** a multi-step workflow duplicated in every caller, and callers coupled to every service.
- **Roles:** Facade (`OrderFacade`), Subsystem (`InventoryService`, `PaymentService`, `ShippingService`, `NotificationService`), Client (`FacadePatternEcommerce`).
- **Flow in the repo:** check stock → take payment → ship → notify, stopping early on failure.
- **Subsystem is still public:** the facade is a convenience, not a wall.
- **Principles:** Least Knowledge (Law of Demeter) and lower coupling.
- **Risk:** the facade turning into a "god class". Keep one facade per use case or area.
- **Seen in:** service-layer classes, Spring `JdbcTemplate`, SLF4J, AWS S3 Transfer Manager.
- **Facade vs Adapter:** a facade simplifies many classes, and an adapter converts one interface.

## The 30-second answer

> "Facade puts one simple interface in front of a complex subsystem. In my repo, placing an order touches four services: inventory, payment, shipping and notification. They must run in order, and each step depends on the previous one succeeding. Instead of every caller repeating that sequence, `OrderFacade` exposes a single `placeOrder(productId, customerId, amount)` method. It checks stock, takes payment, ships and sends a confirmation, and stops early if a step fails. The client makes one call and depends on one class. In Spring applications, this is basically what a good service-layer class does."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a picture of a restaurant waiter, or a building front.

"The word *facade* means the front of a building: you see one clean wall and none of the plumbing behind it. In a restaurant, you don't walk into the kitchen to talk to the chef, the bartender and the cashier. You tell the waiter, and the waiter coordinates everyone. The Facade pattern gives your code a waiter."

### 2. The problem

**Show:** the four service classes side by side.

"Placing an order in our e-commerce app involves four services. `InventoryService` checks stock. `PaymentService` charges the customer. `ShippingService` ships the product. `NotificationService` emails a confirmation.

The order matters, and the rules matter. Don't charge the customer if the product is out of stock. Don't ship if payment failed.

Now imagine the website, the mobile app and an internal admin tool all place orders. If each of them calls these four services itself, the same sequence and the same rules are copied three times. Change the workflow, say by adding a fraud check, and you must change all three. Each client also depends on all four services."

### 3. The idea

"Facade says: put the workflow in one class with one method that describes the task in business terms, `placeOrder`. Clients call that method. The facade knows which services to call and in what order. The services themselves don't know or care that a facade exists."

### 4. Code walkthrough

**Show:** the four subsystem classes briefly.

"Each subsystem class is simple and independent. `checkStock` returns true, `processPayment` returns true, and the shipping and notification services print messages. In a real system, these would call a database, a payment gateway, a courier API and an email service."

**Show:** `OrderFacade.java`.

"Here's the facade. It holds one instance of each service. `placeOrder` takes a product ID, a customer ID and an amount. It prints that it's starting. Then it checks stock, and only if the product is available does it process payment. Only if payment succeeds does it ship and send the confirmation. If either check fails, it prints why and stops. All the sequencing and the failure rules live in this one method."

**Show:** `FacadePatternEcommerce.java`, then run it.

"And here's the client: two lines. Create the facade, and call `placeOrder` with a product, a customer and ₹2,999.50. Running it, you can see each subsystem being called in order, ending with 'Order placed successfully!' The client didn't call any of those services itself."

### 5. What the facade does *not* do

"A common misunderstanding is that a facade *hides* or *locks away* the subsystem. It doesn't. `PaymentService` is still a public class, and an advanced client, like a refunds tool, can still call it directly. The facade is the easy path for the common case, not the only path."

### 6. Where you've seen it

"In a Spring Boot app, a service class like `OrderService` with a `checkout()` method, which calls repositories, a payment client and a message queue, is a facade for your controllers. Spring's `JdbcTemplate` is a facade over JDBC: one `query` call hides opening connections, creating statements, mapping results, translating exceptions and closing everything. And SLF4J literally has *facade* in its name, the Simple Logging Facade for Java."

### 7. Trade-offs

"The benefits: simpler clients, workflow logic in one place, and fewer dependencies for each client. The risk is that a facade can grow into a giant class that knows everything, a 'god object'. Keep facades focused on one area, like ordering or returns, and don't create a facade that just forwards one call to one class, because that adds a layer without simplifying anything."

### 8. Wrap-up

"To summarize: one simple, business-level method in front of several services, workflow and rules in one place, and the subsystem still available for anyone who needs it. If several callers keep repeating the same sequence of calls, that's a sign you need a facade."

## Follow-up questions

**Q: Facade or Adapter?**
A: A facade defines a *new, simpler* interface over *many* classes, to reduce complexity. An adapter makes *one* existing class fit an interface that already exists, to fix incompatibility.

**Q: Facade or Mediator?**
A: A facade is one-way. Clients call the facade, and the subsystem classes don't know it exists. A mediator sits *between* peer objects that talk to each other through it, and those objects do know the mediator.

**Q: Is a Spring `@Service` class a facade?**
A: Often, yes. When a service method coordinates several repositories and external clients for one business action, it's acting as a facade for the controllers.

**Q: How would you make `OrderFacade` testable?**
A: Pass the four services into its constructor instead of creating them with `new` inside the class. Then a test can pass in fakes, for example a `PaymentService` that returns `false`, and check that shipping is never called.

**Q: What if payment succeeds but shipping fails?**
A: The current demo doesn't handle that. A real system would need a compensating action, such as refunding the payment, or wrap the steps in a transaction. In a microservices system, that leads to the Saga pattern. The facade is the natural place to put this coordination.

**Q: Can a system have more than one facade?**
A: Yes, and it usually should. One per use case or area (ordering, returns, user accounts) keeps each one small, instead of one facade for everything.

## Often confused with

| Pattern | Difference |
|---|---|
| Adapter | Converts one interface to another for compatibility. Facade simplifies a group of classes. |
| Mediator | Coordinates communication between peer objects, which know the mediator. Facade's subsystem doesn't know the facade. |
| Proxy | Same interface as one object, controls access to it. Facade is a new interface over many objects. |
| Abstract Factory | Can be used together with Facade to create the subsystem objects the facade needs. |
