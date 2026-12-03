# Decorator: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Decorator adds behavior to an object at runtime by wrapping it in another object with the same interface.
- **Category:** Structural.
- **Problem it solves:** a subclass for every combination of features. With 3 options that's 8 classes, and each new option doubles it.
- **Roles:** Component (`Order`), Concrete component (`ProductOrder`), Base decorator (`OrderDecorator`), Concrete decorators (`SeasonalDiscount`, `GSTTax`, `ExpressDelivery`), Client (`EcommercePOC`).
- **How it works:** each decorator *is an* `Order` and *has an* `Order`. It calls the wrapped order, then adjusts the result.
- **Demo numbers:** ₹60,000 → discount ₹51,000 → GST ₹60,180 → express ₹60,680.
- **Order matters:** putting express delivery before GST gives ₹60,770.
- **Principles:** Open/Closed, composition over inheritance, Single Responsibility (one decorator per feature).
- **Seen in:** `java.io` streams (`BufferedReader`), `Collections.unmodifiableList()`, servlet request wrappers.
- **Don't confuse with:** Adapter (changes the interface), Proxy (controls access), Composite (many children).

## The 30-second answer

> "Decorator adds features to an object by wrapping it, not by subclassing it. The wrapper has the same interface as the object, so you can stack wrappers. In my repo I have a ₹60,000 laptop order, and the price can be affected by a seasonal discount, GST and express delivery, in any combination. Each of those is a decorator. It implements `Order`, holds the `Order` it wraps, and adjusts the price. I wrap the order in a discount, then GST, then express delivery, and get ₹60,680. With inheritance, I'd need a subclass for every combination. With decorators, each feature is one small class. The best-known example in Java is `java.io`: `BufferedReader` wrapping `InputStreamReader` wrapping `FileInputStream`."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a picture of nested boxes or a gift being wrapped.

"Think about wrapping a gift. The gift doesn't change, but each layer of wrapping adds something: paper, a ribbon, a card. And it's still a gift you can hand to someone. The Decorator pattern works the same way: you wrap an object in layers, and each layer adds a feature, without changing the original class."

### 2. The problem

"Our e-commerce site has orders. An order's total can be affected by three independent things: a seasonal discount of 15%, GST of 18%, and an express delivery charge of ₹500. Any order can have any combination.

How would we model that with inheritance? `DiscountedOrder`, `TaxedOrder`, `DiscountedTaxedOrder`, `DiscountedTaxedExpressOrder`... Three options give eight combinations. Add a fourth option, gift wrap, and it's sixteen classes. This is called class explosion. And inheritance is fixed at compile time, so we couldn't add express delivery to an order that already exists."

### 3. The idea

"Decorator replaces 'is a special kind of order' with 'wraps an order'. Each feature becomes one class that *implements* `Order`, so it can be used anywhere an order is expected, and also *holds* an `Order`, the one it decorates. When you ask it for the price, it asks the wrapped order first, then applies its own change. Because a decorator is an order, you can wrap a decorator in another decorator, as many layers as you like."

### 4. Code walkthrough

**Show:** `Order.java` and `ProductOrder.java`.

"`Order` is our *component* interface, with `getDescription()` and `getTotalPrice()`. `ProductOrder` is the *concrete component*, the real thing being decorated. It just returns the product name and the base price."

**Show:** `OrderDecorator.java`.

"`OrderDecorator` is the *base decorator*. It's abstract, implements `Order`, and stores the wrapped order in a `protected` field called `wrappedOrder`, so subclasses can use it. By default it simply forwards both methods. That means a concrete decorator only overrides what it wants to change."

**Show:** `SeasonalDiscount.java`, `GSTTax.java`, `ExpressDelivery.java`.

"Now the concrete decorators. Each one is tiny. `SeasonalDiscount` takes the wrapped price and multiplies it by 0.85, and adds '+ Seasonal Discount (15%)' to the description. `GSTTax` multiplies by 1.18. `ExpressDelivery` adds 500. Each class has exactly one job."

**Show:** `EcommercePOC.java`, then run it.

"In the demo, we start with a ₹60,000 laptop. Then we wrap it: `order = new SeasonalDiscount(order)`. The variable is still an `Order`, but now it's a discount wrapped around the product. We print ₹51,000. Wrap it in GST, and we get ₹60,180. Wrap it in express delivery, and we get ₹60,680.

What happens when we call `getTotalPrice()` on the outermost object? `ExpressDelivery` asks `GSTTax`, which asks `SeasonalDiscount`, which asks `ProductOrder`. The product returns 60,000, then each layer applies its change on the way back out. The description is built the same way, which is why it reads in the order the wrappers were added."

### 5. The order of decorators matters

"Here's a subtle point that's great to bring up in an interview. Discount and GST are both multiplications, so their order doesn't change the total. But express delivery is a fixed fee. If I wrap express delivery *before* GST, GST is charged on the delivery fee too, and the total becomes ₹60,770 instead of ₹60,680. So the code that builds the chain has to follow the business rule. Decorators give you flexibility, and you're responsible for using it correctly."

### 6. Where you've seen it

**Show:** `new BufferedReader(new InputStreamReader(new FileInputStream("orders.txt")))`.

"Java's I/O library is built on decorators. `FileInputStream` reads raw bytes from a file. `InputStreamReader` turns them into characters, which is actually the adapter part. `BufferedReader` adds buffering and the `readLine()` method. Each layer adds one capability. `Collections.unmodifiableList` is a decorator too: it wraps your list and makes every write method throw."

### 7. Trade-offs

"The benefits: each feature is one small class, you can combine features freely at runtime, and the original class never changes, which is the Open/Closed Principle. The costs: many small objects, stack traces that go through several layers, and bugs if wrappers are applied in the wrong order. Also, once an object is wrapped, `instanceof ProductOrder` returns false, so code shouldn't depend on concrete types."

### 8. Wrap-up

"To summarize: same interface, wraps one object, adds behavior before or after forwarding the call. Use Decorator when features combine freely, and remember that the order of wrapping is a business decision."

## Follow-up questions

**Q: Why not just use inheritance?**
A: Inheritance needs a subclass for every combination, and the combination is fixed at compile time. Decorators need one class per feature and can be combined at runtime in any order.

**Q: Decorator or Proxy?**
A: They're built the same way: same interface, wrapping one object. The intent differs. A decorator *adds* behavior, and the client usually builds the stack. A proxy *controls access* (lazy loading, security checks, caching, remote calls), and the client usually doesn't know it's there.

**Q: Decorator or Adapter?**
A: A decorator keeps the interface and adds behavior. An adapter changes the interface and keeps the behavior.

**Q: How would you remove a decorator after it's applied?**
A: You can't directly unwrap from the outside, because each layer only knows its inner object. Usually you rebuild the chain from the base object. If removal is common, a list of rules applied by one class may be a better design.

**Q: Is `double` a good type for money?**
A: No. Floating-point math can't represent many decimal values exactly, so rounding errors creep in. Production code should use `BigDecimal` with an explicit rounding mode, or store amounts in paise as a `long`. `double` keeps this demo readable.

**Q: Why is `wrappedOrder` `protected` and not `private`?**
A: The concrete decorators are subclasses and need to call the wrapped order. An alternative is to keep it `private` and have subclasses call `super.getTotalPrice()`, which also forwards to the wrapped order.

**Q: Where does Spring use decorators?**
A: Spring wraps beans to add behavior like transactions, caching and security. Those wrappers are created by Spring AOP and are usually described as proxies, but the structure is the same: same interface, wraps the real bean, adds behavior around each call.

## Often confused with

| Pattern | Interface compared with the wrapped object | Purpose |
|---|---|---|
| Decorator | Same | Add behavior, stackable |
| Proxy | Same | Control access to the object |
| Adapter | Different | Make an incompatible interface fit |
| Composite | Same | Hold *many* children in a tree, not wrap one |
| Chain of Responsibility | Same handler interface | Each handler may stop the chain. Decorators always pass the call on. |
