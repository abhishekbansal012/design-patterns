# Factory Pattern

**Category:** Creational | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Put object creation in one place, so client code asks for an object by *what it is* ("an SMS notification") instead of naming the concrete class to instantiate.

## Problem

Without a factory, every place that sends a notification has its own `if`/`switch` that picks `EmailNotification`, `SMSNotification` or `PushNotification` and calls `new`. When a new channel such as WhatsApp is added, every one of those places must change. The client code is also tied to every concrete class.

## Solution

Clients depend only on the `Notification` interface. A factory class owns the decision of which concrete class to create and returns it as a `Notification`.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Product | Common interface for everything the factory creates | `Notification` |
| Concrete products | The actual implementations | `EmailNotification`, `SMSNotification`, `PushNotification` |
| Factory | Chooses and creates the concrete product | `NotificationFactory` |
| Client | Asks the factory, then uses the interface | `NotificationService` |

## Example in this repo

`NotificationFactory` keeps a `Map<String, Supplier<Notification>>` registry that maps a type key to a constructor reference:

```java
notificationMap.put("EMAIL", EmailNotification::new);
notificationMap.put("SMS", SMSNotification::new);
notificationMap.put("PUSH", PushNotification::new);
```

`createNotification(type)` upper-cases the key, looks up the `Supplier`, and calls `get()` to create a fresh object. An unknown type throws `IllegalArgumentException`. Using a map instead of a `switch` means that adding a channel is a single new line in the registry.

### Simple Factory and Factory Method

What this repo implements is usually called a **Simple Factory** (or static factory): one class with one creation method. It is the version most teams use day to day, but strictly speaking it is not one of the 23 Gang of Four patterns.

The GoF **Factory Method** pattern uses inheritance instead. A base class declares an abstract creation method, and each subclass overrides it to decide which product to create:

```java
abstract class NotificationSender {
    protected abstract Notification createNotification(); // the factory method

    public void send() {
        Notification n = createNotification();
        n.notifyUser();
    }
}

class SmsSender extends NotificationSender {
    @Override
    protected Notification createNotification() { return new SMSNotification(); }
}
```

Both approaches hide `new` from the client. A Simple Factory makes the choice with a key at runtime. In Factory Method, the subclass makes the choice.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.factory.NotificationService
```

Expected output:

```
Sending an Email Notification
Sending an SMS Notification
Sending a Push Notification
```

## When to use

- The concrete class to create depends on input or configuration (user preference, a config value, a message type).
- Several places create the same family of objects, and you want that decision in one place.
- You want callers to depend on an interface, not on concrete classes.

## When not to use

- There is only one implementation, and no realistic second one is coming. Calling `new` directly is clearer.
- The created objects need very different constructor arguments. A single `create(type)` method then turns into a long parameter list. A Builder or separate factories fit better.

## Real-world examples

- `java.util.Calendar.getInstance()` and `java.text.NumberFormat.getInstance()` return a subclass chosen for the current locale.
- `java.sql.DriverManager.getConnection(url)` returns a driver-specific `Connection`.
- `List.of(...)` and `Map.of(...)` return different internal implementations depending on the number of elements.
- Spring's `BeanFactory` creates beans from configuration.
- Creating a payment-gateway client (Stripe, Razorpay, PayPal) or a database connection from a config value.
