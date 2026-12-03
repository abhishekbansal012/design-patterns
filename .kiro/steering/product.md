---
inclusion: always
---

# Product

A personal repository of Gang of Four design patterns in plain Java 17, used for learning, interview preparation and recording explainer videos. Each pattern is a small package with a runnable `main()` demo built on a business scenario, a `README.md` reference and an `INTERVIEW.md` guide written to be spoken. Nothing is shipped as an application or library.

## Implemented patterns

| Category | Patterns |
|---|---|
| Creational | Singleton, Factory (code is a Simple Factory; the docs also explain GoF Factory Method), Abstract Factory, Builder, Prototype |
| Structural | Adapter, Composite, Decorator, Facade |
| Behavioral | Observer, State, Strategy |

- Singleton has three variants (single-thread, unsafe multi-thread, thread-safe double-checked locking) plus `singleton/concepts/`, which demos the Java features singletons depend on: `static`, `volatile`, the holder idiom and class loaders.
- Prototype has `Cloneable` and serialization variants.
- Observer has no `INTERVIEW.md` yet, and its `README.md` predates the current README format.

## Rules

- Favor readability over production concerns, because each example must teach one idea at a glance. Use no frameworks, persistence or real network calls.
- Simulate external systems (S3, FSx, payment gateways, email/SMS) with `System.out.println`, because demos must run with only the JDK.
- Ground each example in a realistic business scenario: e-commerce orders, payments, product catalogs, invoices, document approval, notifications, AWS/Azure/GCP resources.
- Use ₹ for money and 18% GST in new examples, as Decorator, Facade and `singleton/concepts` do. Strategy and Composite still print `$`.
- Name classes after the pattern's textbook roles (`DocumentContext`/`DocumentState`, `OrderDecorator`, `CloudResourceFactory`, `OrderFacade`) so readers can map code to the pattern's structure.
- Leave deliberately broken code as it is, because each piece exists to be compared with a correct version. Do not "fix" these:
  - `singleton/multithread/NonSafeMultiThreadedSingleton` (compare `singleton/threadsafesingleton/Singleton`)
  - `singleton/concepts/NonVolatileOrderPoller` (compare `VolatileOrderPoller`)
  - the `volatile int` counter in `singleton/concepts/OrderCounter` (compare its `AtomicInteger`)
- When adding, renaming or removing a pattern, update the pattern table and links in the root `README.md` and in the category `README.md` (`creational/`, `structural/` or `behavioral/`).
