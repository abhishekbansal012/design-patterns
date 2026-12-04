# Design Patterns Overview

The 23 Gang of Four (GoF) design patterns are grouped into three categories based on **what problem they solve**.

## The Three Categories at a Glance

| | Creational | Structural | Behavioral |
|---|---|---|---|
| **Core question** | How do I **build** an object? | How do I **connect** objects into a bigger structure? | How do objects **talk to** each other? |
| **Focus** | Object creation & configuration | Relationships and wiring between objects | Algorithms and responsibility distribution |
| **Typical problem** | Too much `new`, hardcoded class names | Incompatible interfaces, bloated classes, rigid hierarchies | Tight coupling between sender and receiver |
| **Result** | Flexible, decoupled object creation | Clean, flexible structures that are easy to extend | Loosely coupled interactions |

---

## Creational Patterns

> **Theme:** Control and simplify how objects come to life. The client shouldn't need to know which class it's getting or how it's being built.

| Pattern | One-line summary |
|---|---|
| **Singleton** | Ensures a class has only one instance and provides a global access point to it. |
| **Factory Method** | Defines an interface for creating an object, but lets subclasses decide which class to instantiate. |
| **Abstract Factory** | Creates families of related objects without specifying their concrete classes. |
| **Builder** | Constructs a complex object step-by-step, separating construction from representation. |
| **Prototype** | Creates new objects by cloning an existing object instead of building from scratch. |

### When to reach for Creational

- Object creation logic is complex, conditional, or repeated everywhere.
- You want to decouple client code from specific classes it instantiates.
- You need multiple variants of a product family that must stay consistent (Abstract Factory).
- You need a single shared instance across the system (Singleton).

---

## Structural Patterns

> **Theme:** Define how objects are **wired together** — which object holds a reference to which, and what shape that graph of relationships takes.

### What does "composed" mean?

In everyday language: composition = combining smaller parts to make something bigger.

In code, it means one object **holds a reference** to another object and uses it to do work:

```java
class GSTDecorator {
    private Order wrappedOrder;   // ← this is composition: GSTDecorator "has a" Order

    public double getTotal() {
        return wrappedOrder.getTotal() * 1.18;  // delegates, then adds GST
    }
}
```

This is the opposite of **inheritance** (which is "is-a"). Composition is "**has-a**".

The key insight: by choosing **which objects hold references to which**, you change what the system can do — without changing any class's code.

### Inheritance vs Composition

```
Inheritance (rigid, baked in at compile time):
  Order
    └── GSTOrder          ← hardcoded, can't swap at runtime
          └── GSTWithShippingOrder

Composition (flexible, wired at runtime):
  BasicOrder
    ← wrapped by GSTDecorator
        ← wrapped by ShippingDecorator
            ← wrapped by DiscountDecorator  ← stack/unstack any time
```

With inheritance you get a fixed class tree. With composition you snap pieces together like LEGO — you can rearrange, swap, or add pieces without breaking anything else.

### The different "shapes" of composition

Each structural pattern is just a different **shape** of wiring:

| Shape | Pattern | What the wiring looks like |
|---|---|---|
| **Wrapper** | Decorator | A wraps B, adds behaviour, delegates the rest to B |
| **Translator wrapper** | Adapter | A wraps B, translates B's interface into one the client understands |
| **Gatekeeper wrapper** | Proxy | A wraps B, controls or intercepts access to B |
| **Tree** | Composite | Objects hold references to other objects of the **same type**, forming a hierarchy |
| **Single front door** | Facade | One object holds references to many objects inside a subsystem; exposes one clean interface |
| **Decoupled pair** | Bridge | An abstraction and an implementation each have their own hierarchy; linked by one reference between them |
| **Shared core** | Flyweight | Many objects share a single common object for the parts of their state that are identical |

### Pattern summaries

| Pattern | One-line summary |
|---|---|
| **Adapter** | Wraps an incompatible object to make it look like what the client expects — a translator. |
| **Bridge** | Separates an abstraction from its implementation so the two hierarchies can grow independently. |
| **Composite** | Builds tree structures where individual items and groups are treated identically by the client. |
| **Decorator** | Wraps an object to stack new behaviour on top at runtime, without touching its class. |
| **Facade** | Presents one simple interface that hides an entire complex subsystem behind it. |
| **Flyweight** | Splits object state into shared (intrinsic) and unique (extrinsic) parts to save memory. |
| **Proxy** | Stands in for another object to control, cache, or log access to it. |

### When to reach for Structural

- You need to plug two incompatible systems together (Adapter).
- You want to add behaviour at runtime without subclassing (Decorator).
- A tree of items needs to be treated uniformly — a file and a folder, a line item and a cart (Composite).
- A subsystem is complex and you want to hide that behind a clean API (Facade).
- You want to intercept or control access to an object without the caller knowing (Proxy).

---

## Behavioral Patterns

> **Theme:** Define how objects **talk to each other** — who sends a message, who receives it, and how responsibility is passed around — without hardcoding those relationships.

| Pattern | One-line summary |
|---|---|
| **Chain of Responsibility** | Passes a request along a chain of handlers; each decides to handle it or forward it. |
| **Command** | Wraps a request as an object so it can be queued, logged, or undone. |
| **Interpreter** | Defines a grammar and interprets sentences in that language (useful for rule engines, parsers). |
| **Iterator** | Provides a standard way to traverse a collection without exposing its internal structure. |
| **Mediator** | Centralises communication — objects talk to a mediator instead of each other directly. |
| **Memento** | Captures and stores an object's internal state so it can be restored later (undo / snapshot). |
| **Observer** | An object notifies a list of dependents automatically when its state changes (publish–subscribe). |
| **State** | An object's behaviour changes based on its internal state — as if it changed its class. |
| **Strategy** | Defines a family of interchangeable algorithms; the client picks one at runtime. |
| **Template Method** | Defines the skeleton of an algorithm in a base class; subclasses fill in specific steps. |
| **Visitor** | Lets you add new operations to a class hierarchy without modifying any of those classes. |

### When to reach for Behavioral

- An object's behaviour depends on its current state (State).
- You want to swap algorithms without changing the client (Strategy).
- Many objects need to react when one object changes (Observer).
- You want to avoid a chain of `if/else` for routing a request (Chain of Responsibility).
- You need undo/redo or history (Command + Memento).

---

## Quick mental model

```
Something needs to be CREATED cleanly?       → Creational
Something needs to be CONNECTED cleanly?     → Structural
Something needs to TALK cleanly?             → Behavioral
```

Another way to remember:

- Creational = **factory floor** (how things are made)
- Structural = **architecture blueprint** (how things fit together)
- Behavioral = **org chart + communication protocol** (who does what and how they coordinate)

---

## Patterns implemented in this repo

| Category | Implemented |
|---|---|
| Creational | Singleton · Factory · Abstract Factory · Builder · Prototype |
| Structural | Adapter · Composite · Decorator · Facade |
| Behavioral | Observer · State · Strategy |
