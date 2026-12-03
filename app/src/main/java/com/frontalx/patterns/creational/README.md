# Creational Patterns

Creational patterns deal with **how objects are created**. They move the `new` keyword and the decision about which class to instantiate out of business code, so that code depends on interfaces instead of concrete classes.

| Pattern | Question it answers | Example in this repo | Docs |
|---|---|---|---|
| Singleton | How do I make sure only one instance exists? | Lazy, unsafe multi-threaded, and double-checked locking versions | [README](singleton/README.md) · [Interview](singleton/INTERVIEW.md) |
| Factory | How do I create the right object from a type, without the caller naming the class? | `NotificationFactory` returns email, SMS or push notifications | [README](factory/README.md) · [Interview](factory/INTERVIEW.md) |
| Abstract Factory | How do I create a family of related objects that must match? | `CloudResourceFactory` for AWS, Azure and GCP storage and compute | [README](abstractfactory/README.md) · [Interview](abstractfactory/INTERVIEW.md) |
| Builder | How do I build an object with many optional fields, readably and immutably? | `OrderBuilder` for an e-commerce `Order` | [README](builder/README.md) · [Interview](builder/INTERVIEW.md) |
| Prototype | How do I create an object by copying an existing one? | Deep copy of an `Employee` with `Cloneable` and with serialization | [README](prototype/README.md) · [Interview](prototype/INTERVIEW.md) |

## How to tell them apart

- **Singleton** limits the *number* of instances to one.
- **Factory** decides *which class* to create for one product.
- **Abstract Factory** decides which *family* of classes to create, so related products always match.
- **Builder** controls *how* one complex object is assembled, step by step.
- **Prototype** creates an object by *copying* an existing one instead of constructing it.
