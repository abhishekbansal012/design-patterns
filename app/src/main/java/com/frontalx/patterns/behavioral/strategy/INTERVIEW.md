# Strategy: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Strategy puts each version of an algorithm in its own class behind one interface, so the caller can pick or swap it at runtime.
- **Category:** Behavioral.
- **Everyday analogy:** getting to the airport. You can drive, take a cab or take the train. The goal is the same, and you pick the route.
- **Problem it solves:** a growing `if`/`else` that picks between algorithms inside one class.
- **Roles:** Strategy (`PaymentStrategy`), Concrete strategies (`CreditCardPayment`, `PayPalPayment`), Context (`PaymentContext`), Client (`StrategyPatternExample`).
- **Key point:** `PaymentContext` has no `if` statements. It just calls `pay()`.
- **Adding UPI:** one new class, and the context doesn't change.
- **Principles:** Open/Closed, composition over inheritance, and depending on an interface.
- **Modern Java:** a single-method strategy can be a lambda.
- **Strategy vs State:** the client picks the strategy, while states switch themselves.
- **Seen in:** `Comparator`, `RejectedExecutionHandler`, Spring Security `PasswordEncoder`.

## The 30-second answer

> "Strategy lets you swap algorithms at runtime by putting each one behind a common interface. In my repo, a checkout supports credit card and PayPal. `PaymentStrategy` has one method, `pay(amount)`, and each payment type is its own class. `PaymentContext` holds a strategy and calls `pay()` without any if-else. The client sets credit card, pays 100, switches to PayPal, and pays 200. To add UPI, I write one class and nothing else changes. Java's `Comparator` is the everyday example: `list.sort()` is the context, and the comparator you pass is the strategy."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a checkout screen with several payment options.

"Every checkout page asks the same question: how would you like to pay? Card, PayPal, UPI, wallet. The goal is identical, and only *how* it's done changes. That's exactly what the Strategy pattern is for. It's also one of the patterns you use most in Java, often without realizing it."

### 2. The problem

**Show:** a snippet like `if (method.equals("CARD")) { ... } else if (method.equals("PAYPAL")) { ... }`.

"Without a pattern, the checkout has a `pay` method with an `if`/`else`: if it's a card, validate the card and charge it. If it's PayPal, redirect to PayPal. Next quarter we add UPI, then wallets, then 'buy now, pay later'. That method keeps growing, every payment type's code is mixed into one class, and a change to PayPal risks breaking cards. Testing one method in isolation is hard too."

### 3. The idea

"Strategy says: pull each algorithm out into its own class, give them all the same interface, and let the main class hold *one* of them. The main class, called the *context*, doesn't care which one it holds. It just calls the method. Whoever uses the context decides which strategy to plug in, and can change it at runtime."

### 4. Code walkthrough

**Show:** `PaymentStrategy.java`.

"The *strategy* interface is `PaymentStrategy`, with one method, `pay(int amount)`."

**Show:** `CreditCardPayment.java` and `PayPalPayment.java`.

"The *concrete strategies* are `CreditCardPayment` and `PayPalPayment`. Each one implements `pay` its own way. Here they just print a message, but in a real app, this is where the card gateway or PayPal API call would go. Each class has one reason to change."

**Show:** `PaymentContext.java`.

"The *context* is `PaymentContext`. It has a `PaymentStrategy` field, a `setPaymentStrategy` method to plug one in, and `executePayment`, which calls `paymentStrategy.pay(amount)`. Look closely: there isn't a single `if` in this class. It has no idea whether it's dealing with a card or PayPal, and it doesn't need to."

**Show:** `StrategyPatternExample.java`, then run it.

"In the client, we create the context, set credit card as the strategy, and pay 100. Then we *swap* to PayPal on the same context object and pay 200. The output shows 'Paid $100 using Credit Card' and then 'Paid $200 using PayPal'. Same context, different behavior, chosen at runtime."

### 5. Adding a new payment method

"Now the business wants UPI. I write a `UPIPayment` class that implements `PaymentStrategy`. That's it. `PaymentContext` doesn't change, and neither do the card or PayPal classes. That's the Open/Closed Principle: open for extension, closed for modification.

Since `PaymentStrategy` has only one method, it's a functional interface, so for something small I could even pass a lambda instead of writing a class."

### 6. Where you've seen it

**Show:** `orders.sort(Comparator.comparing(Order::getPrice))`.

"`Comparator` is the most common strategy in Java. `list.sort` is the context. It knows *how* to sort, and the comparator you pass tells it *how to compare*: by price, by date, by name. Thread pools use the same idea with `RejectedExecutionHandler`, which decides what happens when the pool is full. In Spring Security, `PasswordEncoder` is a strategy: you can plug in BCrypt or Argon2 without changing login code."

### 7. Strategy vs State

"These two look identical on a class diagram, so be ready for this question. In Strategy, the *client* chooses the algorithm, and the strategies are independent. `CreditCardPayment` knows nothing about `PayPalPayment`. In State, the *state objects themselves* trigger the change. Draft knows that Review comes next. Strategy is 'which way should I do this?', and State is 'what stage am I in?'"

### 8. Trade-offs

"The benefits: no conditionals in the context, each algorithm isolated and testable, and new algorithms added without touching existing code. The costs: more classes, and the client must know which strategies exist so it can pick one. In real apps, that choice usually comes from a factory, a config value or a `Map<String, PaymentStrategy>` of Spring beans, so the client doesn't hard-code it."

### 9. Wrap-up

"To summarize: one interface, one class per algorithm, and a context that delegates without knowing which one it has. Whenever you see an `if`/`else` choosing between ways of doing the same job, think Strategy."

## Follow-up questions

**Q: Strategy or State?**
A: Same structure. With Strategy, the client selects the algorithm, and strategies are unaware of each other. With State, the states change the context's state themselves as part of their behavior.

**Q: Strategy or Template Method?**
A: Both let you vary part of an algorithm. Template Method uses *inheritance*: a base class fixes the steps, and subclasses override some of them, chosen at compile time. Strategy uses *composition*: the whole algorithm is a separate object that can be swapped at runtime.

**Q: How does the application choose the right strategy?**
A: Usually from input or configuration. A common Spring approach is to make each strategy a bean, inject a `Map<String, PaymentStrategy>`, and look up the one matching the user's selection. That combines Strategy with a simple factory.

**Q: What happens if `executePayment` is called before a strategy is set?**
A: In this demo, a `NullPointerException`. Better options are to require the strategy in the constructor, set a sensible default, or check for null and throw a clear `IllegalStateException`.

**Q: Can a lambda be a strategy?**
A: Yes. Any single-method interface is a functional interface, so `context.setPaymentStrategy(amount -> ...)` works. It's ideal for small, stateless strategies. Use classes when the strategy has its own fields or more complex logic.

**Q: Is `int` a good type for the amount?**
A: For a demo, yes. In production I'd use `BigDecimal`, or a `long` in the smallest currency unit, together with a currency code, to avoid rounding errors and currency confusion.

## Often confused with

| Pattern | Difference |
|---|---|
| State | States switch themselves. Strategies are chosen from outside. |
| Template Method | Varies steps through subclasses, decided at compile time. Strategy varies the whole algorithm through composition, at runtime. |
| Command | Wraps a *request* (do this action, later or undoably). Strategy wraps *how* to do a task. |
| Factory | Often used *with* Strategy to pick the right strategy from input. |
