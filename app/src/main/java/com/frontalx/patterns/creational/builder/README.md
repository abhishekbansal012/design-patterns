# Builder Pattern

**Category:** Creational | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Build a complex object step by step, setting only the parts you need, and get back a finished, usually immutable, object at the end.

## Problem

An e-commerce `Order` has two required fields (order ID, customer name) and several optional ones (shipping address, payment method, gift wrap, discount code). The usual alternatives both have problems:

- **Telescoping constructors:** one constructor per combination of fields. The number grows quickly, and a call like `new Order("ORD1", "Bob", null, null, true, "HOLIDAY50")` is hard to read and easy to get wrong when two arguments have the same type.
- **Empty constructor plus setters:** the object is mutable and can be used while it is only half set up.

## Solution

Move construction into a separate builder class. The builder takes the required fields in its constructor, exposes one chainable method per optional field, and creates the final object in `build()`. The product has only `final` fields and getters.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Product | The complex object being built. Immutable. | `Order` |
| Builder | Holds the values while you set them, then creates the product | `OrderBuilder` |
| Client | Chains builder calls and calls `build()` | `EcommerceOrderExample` |

The GoF book also describes a *Director* that runs a fixed sequence of builder steps, and an abstract builder with several concrete builders. Modern Java code, including this example, usually uses only the fluent builder shown here, as described in *Effective Java*.

## Example in this repo

- `OrderBuilder(orderId, customerName)` takes the required fields, so an order can't be built without them.
- Optional fields have defaults: `"Not Provided"`, `"Cash on Delivery"`, `false`, `"None"`.
- Each `setXxx(...)` method returns `this`, which allows chaining.
- `build()` passes every value to the `Order` constructor.
- `Order` has only `private final` fields and getters, so it can't change after it is built.

```java
Order giftOrder = new OrderBuilder("ORD98765", "Bob Johnson")
        .setShippingAddress("456, Park Avenue, LA")
        .setGiftWrap(true)
        .setDiscountCode("HOLIDAY50")
        .build();
```

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.builder.EcommerceOrderExample
```

Expected output:

```
Order [Order ID=ORD12345, Customer=John Doe, Address=Not Provided, Payment=Cash on Delivery, Gift Wrap=false, Discount Code=None]
Order [Order ID=ORD56789, Customer=Alice Smith, Address=123, Main Street, NY, Payment=Credit Card, Gift Wrap=false, Discount Code=None]
Order [Order ID=ORD98765, Customer=Bob Johnson, Address=456, Park Avenue, LA, Payment=Cash on Delivery, Gift Wrap=true, Discount Code=HOLIDAY50]
```

## When to use

- A class has many parameters, especially many optional ones (a common rule of thumb is four or more).
- You want the finished object to be immutable.
- You want readable construction code where each value is labeled by a method name.
- You need to validate a combination of fields before the object exists.

## When not to use

- The class has two or three fields. A constructor is clearer.
- The object is meant to be mutable and changed often after creation.

## Real-world examples

- `StringBuilder` builds a `String` step by step.
- `java.net.http.HttpRequest.newBuilder()` and `HttpClient.newBuilder()`.
- `Stream.builder()` and `Locale.Builder`.
- Lombok's `@Builder` annotation generates a builder for you.
- Spring's `UriComponentsBuilder` and `ResponseEntity.ok().header(...).body(...)`.
