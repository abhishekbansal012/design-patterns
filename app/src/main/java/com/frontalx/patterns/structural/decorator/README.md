# Decorator Pattern

**Category:** Structural | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Add responsibilities to an object at runtime by wrapping it in another object that has the same interface, instead of creating a subclass for every combination of features.

## Problem

An order's price can change in several independent ways: a seasonal discount, GST and an express-delivery fee. Each order may have any combination of them. With inheritance you would need a subclass per combination (`DiscountedOrder`, `DiscountedTaxedOrder`, `TaxedExpressOrder`, ...). Three options already give 8 combinations, and each new option doubles the count. Subclasses are also fixed at compile time, so you can't add a charge to an existing order at runtime.

## Solution

Make each option a small wrapper class that implements the same `Order` interface and holds the `Order` it wraps. Each wrapper calls the wrapped order and then adjusts the result. Because a wrapper is itself an `Order`, wrappers can be stacked in any number and any order.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Component | Interface shared by the real object and all decorators | `Order` (`getDescription()`, `getTotalPrice()`) |
| Concrete component | The base object being decorated | `ProductOrder` |
| Base decorator | Implements the component and holds the wrapped object. By default it forwards every call. | `OrderDecorator` (`protected Order wrappedOrder`) |
| Concrete decorators | Add their own behavior before or after forwarding | `SeasonalDiscount` (×0.85), `GSTTax` (×1.18), `ExpressDelivery` (+₹500) |
| Client | Builds the chain of wrappers | `EcommercePOC` |

## Example in this repo

The demo starts with a ₹60,000 laptop and wraps it one layer at a time:

```java
Order order = new ProductOrder("Laptop", 60000);
order = new SeasonalDiscount(order);  // 60000 × 0.85 = 51000
order = new GSTTax(order);            // 51000 × 1.18 = 60180
order = new ExpressDelivery(order);   // 60180 + 500  = 60680
```

Each call to `getTotalPrice()` travels from the outermost decorator to the `ProductOrder` and back, and each layer adjusts the price on the way out. `getDescription()` builds the text the same way.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.structural.decorator.EcommercePOC
```

Expected output:

```
Product: Laptop -> ₹60000.0
Product: Laptop + Seasonal Discount (15%) -> ₹51000.0
Product: Laptop + Seasonal Discount (15%) + GST (18%) -> ₹60180.0
Product: Laptop + Seasonal Discount (15%) + GST (18%) + Express Delivery -> ₹60680.0
```

## The order of decorators matters

Discount and GST are both multiplications, so swapping those two gives the same total. Express delivery adds a fixed fee, so its position changes the result:

| Wrapping order | Total |
|---|---|
| Discount → GST → Express (demo) | ₹60,680 |
| Discount → Express → GST (GST also charged on delivery) | ₹60,770 |

Which order is correct is a business rule. The code that builds the chain must apply it.

## When to use

- You need to add optional features to objects in many combinations.
- Features must be added or removed at runtime.
- You can't or don't want to change the original class (Open/Closed Principle).

## When not to use

- There are only one or two fixed variations. A subclass or a flag is simpler.
- The order of wrapping is easy to get wrong and causes bugs. Consider an explicit pipeline or a list of rules instead.
- Code depends on the concrete class of the object. After wrapping, `order instanceof ProductOrder` is `false`.

## Real-world examples

- `java.io` streams: `new BufferedReader(new InputStreamReader(new FileInputStream("a.txt")))`. `BufferedInputStream`, `GZIPInputStream` and `DataInputStream` are decorators.
- `Collections.unmodifiableList(list)` and `Collections.synchronizedList(list)` wrap a list and change how it behaves.
- Servlet `HttpServletRequestWrapper` and `HttpServletResponseWrapper`.
- Spring's `TransactionAwareDataSourceProxy` wraps a `DataSource` and makes it aware of Spring-managed transactions.
