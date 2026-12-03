# Builder: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Builder constructs a complex object step by step and returns a finished, usually immutable, object.
- **Category:** Creational.
- **Problems it solves:** telescoping constructors, unreadable argument lists, and half-built mutable objects.
- **Roles:** Product (`Order`), Builder (`OrderBuilder`), Client (`EcommerceOrderExample`). GoF also has an optional Director.
- **Repo details:** required fields go in the builder's constructor, optional fields have defaults, each setter returns `this`, and `build()` creates the `Order`.
- **Immutability:** `Order` has only `private final` fields and getters.
- **Best place for validation:** `build()`, because it sees all the values together.
- **Common improvement:** make the builder a `static` nested class of the product, with a `private` product constructor.
- **Seen in:** `StringBuilder`, `HttpRequest.newBuilder()`, `Stream.builder()`, Lombok `@Builder`.
- **Avoid when:** the class has only two or three fields.

## The 30-second answer

> "Builder separates how an object is assembled from the object itself. I use it when a class has many optional fields. In my repo, an e-commerce `Order` needs an order ID and customer name, and can optionally have a shipping address, payment method, gift wrap and discount code. Instead of a constructor with six arguments, `OrderBuilder` takes the two required values, then I chain only the optional calls I need and call `build()`. Unset fields get sensible defaults, and the resulting `Order` has only final fields, so it's immutable and never half-initialized."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the `builder` folder.

"If you've used `StringBuilder` or Lombok's `@Builder`, you've already used this pattern. Builder is about creating objects that have a lot of fields, many of them optional, in a way that's readable and safe. Let's look at an online order."

### 2. The problem

**Show:** a call like `new Order("ORD1", "Bob", null, null, true, "HOLIDAY50")`.

"An order always has an ID and a customer. It *may* have a shipping address, a payment method, gift wrapping and a discount code. How do we create it?

Option one is a constructor that takes all six values. Look at this call: two nulls, a `true`, and a string. Without checking the constructor, can you tell which null is the address and which is the payment method? It's also easy to swap two string arguments, and the compiler won't complain.

Option two is telescoping constructors: one with two arguments, one with three, one with four, and so on. That explodes as fields are added.

Option three is an empty constructor with setters. That's readable, but now the object is mutable, and between the `new` and the last setter it's in a half-built state that another piece of code could use."

### 3. The idea

"Builder gives us the readability of setters and the safety of a constructor. We put a separate object, the builder, in charge of collecting the values. It has a method for each field, each method returns the builder so calls can be chained, and a final `build()` creates the real object in one go. The real object can then be fully immutable."

### 4. Code walkthrough

**Show:** `Order.java`.

"Here's the product, `Order`. Every field is `private final`. There are getters but no setters. The comment says the constructor is meant to be used only through the builder, and the class has a `toString()` so we can print it."

**Show:** `OrderBuilder.java`.

"Now `OrderBuilder`. The required fields, `orderId` and `customerName`, are `final` and come in through the builder's constructor. You can't even start building an order without them. That's a nice trick: the compiler enforces the required fields.

The optional fields have default values: `"Not Provided"` for the address, `"Cash on Delivery"` for payment, `false` for gift wrap and `"None"` for the discount code.

Each setter assigns its field and returns `this`. Returning the builder is what allows chaining. Finally, `build()` calls the `Order` constructor with all the values and returns the finished, immutable order."

**Show:** `EcommerceOrderExample.java`, then run it.

"The client creates three orders. The basic order passes only the two required fields and calls `build()` right away, so every optional field gets its default. The premium order adds a shipping address and a credit card. The gift order adds an address, gift wrap and a holiday discount code. Each line says exactly what it sets. Running it prints all three, and you can see the defaults filled in where we didn't set anything."

### 5. Making it production-ready

"There are two improvements I'd mention in an interview.

First, validation. `build()` is the perfect place for it, because it sees all the values at once. For example, it can throw if gift wrap is selected but there's no shipping address. With setters on a mutable object, there's no single moment where you can check everything together.

Second, encapsulation. In this example `Order` and `OrderBuilder` are separate package-private classes, and `Order`'s constructor is `protected`, so other classes in the same package could still bypass the builder. The common *Effective Java* style makes the builder a `public static` nested class inside `Order`, with a `private` constructor on `Order`. Then the builder is truly the only way in, and you write `Order.builder("ORD1", "Bob")...build()`."

### 6. Where you've seen it

"`StringBuilder` builds a string piece by piece and gives you the result with `toString()`. Java's `HttpRequest.newBuilder()` sets the URI, headers and timeout before calling `build()`. Lombok's `@Builder` generates all of this code from one annotation, which is why many Spring projects use it for DTOs."

### 7. Trade-offs

"Builder costs an extra class and some duplicated field declarations. For a class with two or three fields, that's not worth it, and a constructor is clearer. It pays off as soon as you have several optional fields, or when immutability and readability matter."

### 8. Wrap-up

"To summarize: required fields in the builder's constructor, optional fields as chainable methods with defaults, and one `build()` that validates and creates an immutable object. Reach for it when constructors start to sprout long argument lists."

## Follow-up questions

**Q: Builder or telescoping constructors?**
A: Builder once there are more than a few parameters, especially optional ones or several of the same type. Calls are self-documenting, and you can't mix up the argument order.

**Q: How do you enforce required fields?**
A: Put them in the builder's constructor, as `OrderBuilder` does. Alternatively, check them in `build()` and throw `IllegalStateException` if they're missing.

**Q: Where do you validate?**
A: In `build()`, before calling the product's constructor, because that's the only point where all values are known together. Throw an exception rather than returning an invalid object.

**Q: What is the Director in the GoF version?**
A: A Director is a class that calls the builder's steps in a fixed order to produce a standard configuration, for example `buildGiftOrder(builder)`. It's optional, and fluent builders in Java rarely use one.

**Q: Is the builder thread-safe?**
A: No, and it doesn't need to be. A builder is normally created, used and discarded by one thread. The product it creates is immutable, and *that* object is safe to share between threads.

**Q: How is Builder different from Abstract Factory?**
A: Builder creates one complex object over several steps. Abstract Factory creates several related objects, each in a single call.

**Q: What would you change in this repo's implementation?**
A: Make `OrderBuilder` a static nested class of `Order` with a private `Order` constructor, so the builder can't be bypassed. Add validation in `build()`. Optionally rename the setters to `shippingAddress(...)` style, because `set` suggests a mutable JavaBean.

## Often confused with

| Pattern | Difference |
|---|---|
| Factory | Returns a finished object in one call and hides *which* class is created. Builder controls *how* one object is assembled. |
| Abstract Factory | Creates a family of objects. Builder creates one. |
| JavaBean setters | Also readable, but the object is mutable and can be used half-built. |
| Prototype | Starts from a copy of an existing object instead of building one up. |
