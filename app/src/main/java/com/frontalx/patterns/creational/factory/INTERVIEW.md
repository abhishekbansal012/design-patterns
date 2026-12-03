# Factory: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** a factory creates objects for you, so client code depends on an interface, not on concrete classes.
- **Category:** Creational.
- **Problem it solves:** `if`/`switch` + `new` blocks copied across the code, which all have to change when a new type is added.
- **Roles:** Product (`Notification`), Concrete products (`EmailNotification`, `SMSNotification`, `PushNotification`), Factory (`NotificationFactory`), Client (`NotificationService`).
- **Repo detail:** a `Map<String, Supplier<Notification>>` registry replaces the `switch`. Adding a channel means adding one line.
- **Be precise:** the repo shows a *Simple Factory*. GoF *Factory Method* lets a subclass decide by overriding a creation method.
- **Principles:** depend on abstractions (Dependency Inversion), and creation logic changes in one place only.
- **Seen in:** `Calendar.getInstance()`, `NumberFormat.getInstance()`, `DriverManager.getConnection()`, `List.of()`, Spring `BeanFactory`.
- **Avoid when:** there is only one implementation, or each type needs very different construction data.

## The 30-second answer

> "A factory hides object creation behind a method, so the client asks for what it needs and gets back an interface. In my repo, a notification service needs email, SMS or push notifications. Instead of every caller writing a switch with `new`, they call `NotificationFactory.createNotification("SMS")` and get a `Notification`. Inside, I use a map from the type name to a constructor reference, so adding WhatsApp is one line. Strictly speaking, that's a Simple Factory. The Gang of Four Factory Method is the inheritance-based version, where a subclass overrides a creation method to decide which product to build."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the `factory` folder.

"Factory is the pattern you'll use most often without noticing. Any time you call `Calendar.getInstance()` or `List.of()`, you're using one. In this video we'll see the problem it solves, walk through a notification example, and clear up a point that confuses many people in interviews: Simple Factory and Factory Method are different things."

### 2. The problem

**Show:** a short snippet with an `if`/`else` chain that creates notifications.

"Imagine an e-commerce app that notifies customers by email, SMS or push notification, depending on their preference. Without a pattern, the order service has an `if`/`else` that checks the type and calls `new EmailNotification()` or `new SMSNotification()`. The payment service has the same `if`/`else`. So does the shipping service.

Now product asks for WhatsApp notifications. You have to find and change every one of those blocks, and if you miss one, you've got a bug. Every service also knows about every concrete notification class, which is exactly the coupling we want to avoid."

### 3. The idea

"The fix is to move the decision into one class whose only job is creating notifications. Callers depend on the `Notification` interface and ask the factory for one by type. Which class actually gets created is the factory's concern."

### 4. Code walkthrough

**Show:** `Notification.java`, then the three implementations.

"We start with the product interface, `Notification`, which has one method, `notifyUser()`. Then come the three concrete products: `EmailNotification`, `SMSNotification` and `PushNotification`. Each one just prints a message, standing in for a real email or SMS API call."

**Show:** `NotificationFactory.java`.

"Here is the factory. Instead of a `switch`, it keeps a static map from a string key to a `Supplier<Notification>`. The values are constructor references, `EmailNotification::new` and so on. A `Supplier` is a recipe: it doesn't create anything until you call `get()`.

`createNotification` upper-cases the type, so `"sms"` and `"SMS"` both work. It looks up the supplier and calls `get()`, which returns a brand-new object each time. If the type isn't in the map, it throws `IllegalArgumentException`, so a typo fails loudly instead of quietly returning null.

The map has a nice property. To add WhatsApp, I write a `WhatsAppNotification` class and add one `put` line here. No caller changes, and no `switch` grows."

**Show:** `NotificationService.java`, then run it.

"The client is `NotificationService`. It asks for EMAIL, SMS and PUSH, and only ever sees the `Notification` interface. Running it prints the three messages."

### 5. Simple Factory and Factory Method

**Show:** the `NotificationSender` / `SmsSender` snippet from the README.

"This is the part that trips people up in interviews. What I just showed is a Simple Factory: one class, one method, and a key that selects the product. It's very common, but it isn't one of the original Gang of Four patterns.

The Gang of Four *Factory Method* uses inheritance. A base class, say `NotificationSender`, contains the shared workflow in `send()`, and it calls an abstract method `createNotification()`. Each subclass, like `SmsSender`, overrides that one method to return its own product. The base class never knows which concrete notification it's using. The subclass decides.

So if an interviewer asks for Factory Method, describe the subclass-overrides-a-creation-method version. Then mention that the map-based Simple Factory is what you'd often write in practice when the choice comes from runtime input."

### 6. Where you've seen it

"`Calendar.getInstance()` gives you a calendar suited to your locale without you naming the class. `DriverManager.getConnection()` returns a MySQL or PostgreSQL connection depending on the URL. `List.of()` returns different internal list classes depending on how many elements you pass. And Spring's `BeanFactory` is a factory for the whole application."

### 7. Trade-offs

"The benefits: creation logic lives in one place, callers depend on interfaces, and adding a type is a small, local change. The costs: you add a class and a layer of indirection. If there's only ever going to be one implementation, a factory is ceremony with no benefit. And if every product needs different constructor arguments, a single `create(type)` method gets awkward. That's when Builder or Abstract Factory fits better."

### 8. Wrap-up

"To summarize: a factory centralizes the decision of which class to instantiate, and clients only see the interface. Simple Factory selects by key. Factory Method lets subclasses decide. Both keep `new` out of your business logic."

## Follow-up questions

**Q: What's the difference between Simple Factory, Factory Method and Abstract Factory?**
A: A Simple Factory is one class with a method that picks a product by parameter. Factory Method is one abstract creation method that subclasses override, creating *one* product. Abstract Factory is an interface with *several* creation methods that produce a family of related products that must be used together, such as storage and compute for one cloud provider.

**Q: Does your factory follow the Open/Closed Principle?**
A: Mostly. The callers are closed for modification. Adding a type still means editing the factory's registry, so the factory itself isn't fully closed. To get there, you could let new types register themselves, or load them with Java's `ServiceLoader`.

**Q: Why `Supplier` instead of storing ready-made instances in the map?**
A: Storing instances would hand the same object to every caller, which is only safe if the objects are stateless and thread-safe. A `Supplier` creates a fresh object on each call. If sharing were intended, storing instances would be a valid choice.

**Q: What happens if someone passes `null`?**
A: `type.toUpperCase()` throws a `NullPointerException`. In production code I'd validate the input first and throw a clear `IllegalArgumentException`, or use an `enum` for the type so invalid values can't compile.

**Q: Why not use an enum instead of a string key?**
A: An enum is safer, because the compiler catches typos and IDEs can autocomplete it. Strings are convenient when the type comes from configuration or user input. A common compromise is to convert the string to an enum at the boundary.

**Q: How does a factory help testing?**
A: Callers depend on the `Notification` interface, so a test can pass in a fake notification. If the factory itself is injected rather than called statically, a test can replace the whole factory.

## Often confused with

| Pattern | Difference |
|---|---|
| Factory Method (GoF) | Inheritance-based. A subclass overrides one creation method. |
| Abstract Factory | Creates a *family* of related products through several methods. |
| Builder | Builds *one* complex object step by step. A factory returns a finished object in one call. |
| Prototype | Creates objects by copying an existing instance instead of calling a constructor. |
