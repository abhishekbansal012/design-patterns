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

### Suggested learning order

Every structural pattern puts one object in front of, or around, another object. Learn them in the order below. Each step changes one thing from the step before, so you learn each pattern by how it differs from the last.

```
Adapter → Facade → Proxy → Decorator → Composite → Flyweight → Bridge
```

| # | Pattern | Question it answers | How it links to the previous one | In this repo |
|---|---|---|---|---|
| 1 | **Adapter** | "This class has the wrong interface. How do I make it fit?" | Starting point. It shows the basic move every later pattern reuses: hold a reference to another object and code against an interface. | [adapter/](app/src/main/java/com/frontalx/patterns/structural/adapter/README.md) (S3 and FSx behind `CloudStorageService`) |
| 2 | **Facade** | "This subsystem has too many classes. How do I give clients one simple entry point?" | Adapter wraps **one** class to match an interface that already exists. Facade wraps **many** classes behind a **new**, simpler interface. | [facade/](app/src/main/java/com/frontalx/patterns/structural/facade/README.md) (`OrderFacade`) |
| 3 | **Proxy** | "How do I control access to an object without the client noticing?" | Adapter and Facade **change** the interface. Proxy keeps the **same** interface and adds lazy loading, caching or permission checks. | [proxy/](app/src/main/java/com/frontalx/patterns/structural/proxy/README.md) (`CachingCatalogProxy` in front of a slow warehouse service) |
| 4 | **Decorator** | "How do I add behaviour to an object at runtime without subclassing?" | Same structure as Proxy: same interface, holds the real object. The intent differs. A Proxy **controls** access. A Decorator **adds** responsibilities, and the client can stack several. | [decorator/](app/src/main/java/com/frontalx/patterns/structural/decorator/README.md) (GST, discount, express delivery) |
| 5 | **Composite** | "How do I treat a single item and a group of items the same way?" | A Decorator wraps **one** child of the same type. A Composite holds **many** children, which forms a tree. The GoF book calls Decorator a "degenerate Composite" with one child. | [composite/](app/src/main/java/com/frontalx/patterns/structural/composite/README.md) (`Category` / `Product`) |
| 6 | **Flyweight** | "I have thousands of similar objects. How do I stop wasting memory?" | Composite trees often have huge numbers of leaf objects. Flyweight shares the common (intrinsic) state between them and passes the varying (extrinsic) state in from outside. | Not yet |
| 7 | **Bridge** | "My classes vary along two dimensions. How do I avoid a subclass for every combination?" | Comes last because it is a decision you make at design time, not a fix you apply later. It also loops back to step 1: Adapter makes incompatible classes work together **after** they exist, while Bridge separates abstraction from implementation **up front** so they never become incompatible. | Not yet |

#### Stage 1: wrapping one object (steps 1–4)

Interviews mix up these four wrappers more than any other patterns. Tell them apart by the interface the client sees:

| Pattern | Interface the client sees | Purpose |
|---|---|---|
| Adapter | Different from the wrapped object's | Make an existing class fit |
| Facade | New and simpler, over many objects | Hide a complex subsystem |
| Proxy | Same as the wrapped object's | Control access |
| Decorator | Same as the wrapped object's | Add behaviour |

#### Stage 2: organizing many objects (steps 5–6)

You move from wrapping one object to organizing many: first as a tree (Composite), then with shared state so the tree stays cheap in memory (Flyweight).

#### Stage 3: designing the hierarchy (step 7)

Bridge makes most sense once you are comfortable choosing composition over inheritance, which every earlier pattern practises.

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

### Suggested learning order

Every behavioral pattern moves a piece of behaviour or responsibility into its own object. Learn them in the order below. Each step changes one thing from the step before, so you learn each pattern by how it differs from the last.

```
Strategy → Template Method → State → Observer → Mediator → Command → Memento → Chain of Responsibility → Iterator → Visitor → Interpreter
```

| # | Pattern | Question it answers | How it links to the previous one | In this repo |
|---|---|---|---|---|
| 1 | **Strategy** | "How do I swap an algorithm without changing the code that uses it?" | Starting point. It shows the basic move every later pattern reuses: put behaviour in its own object behind an interface, and hold a reference to that object. | [strategy/](app/src/main/java/com/frontalx/patterns/behavioral/strategy/README.md) (`CreditCardPayment` and `PayPalPayment` behind `PaymentStrategy`) |
| 2 | **Template Method** | "Several algorithms share the same steps and differ in only a few. How do I write the shared steps once?" | Solves Strategy's problem with **inheritance** instead of **composition**. The base class fixes the order of the steps, and subclasses fill in the steps that vary. Strategy swaps the whole algorithm at runtime. Template Method fixes the skeleton at compile time. | [templatemethod/](app/src/main/java/com/frontalx/patterns/behavioral/templatemethod/README.md) (`PdfInvoiceGenerator` and `CsvInvoiceGenerator` fill in the steps of `InvoiceGenerator.generate()`) |
| 3 | **State** | "An object behaves differently depending on its state. How do I avoid a `switch` in every method?" | Same structure as Strategy: a context holds an object behind an interface and delegates to it. The difference is who does the swapping. The client picks a strategy, while a state object moves the context to the next state itself. | [state/](app/src/main/java/com/frontalx/patterns/behavioral/state/README.md) (`DraftState` → `ReviewState` → `ApprovedState`) |
| 4 | **Observer** | "When one object changes, how do I tell every object that cares, without the first one knowing who they are?" | Stage 1 is about how one object behaves. Observer is about who gets told when it changes. State changes are often exactly what others need to hear about: when a document reaches Approved, its author needs an email. | [observer/](app/src/main/java/com/frontalx/patterns/behavioral/observer/README.md) (`OrderTracker` notifies `EmailSubscriber`, `SMSSubscriber` and `WarehouseSubscriber`) |
| 5 | **Mediator** | "Many objects talk to many others. How do I stop every object depending on every other one?" | Observer handles one-to-many notifications. When objects both send and receive, direct links turn into a many-to-many web. Mediator routes all of that communication through one central object. | Not yet |
| 6 | **Command** | "How do I turn a request into an object so I can queue, log or undo it?" | Like a strategy, a command is behaviour held in an object. A strategy is one way of doing a job. A command is one specific request, with its receiver and arguments, that you can keep, queue, log or undo. | Not yet |
| 7 | **Memento** | "How do I save an object's state and restore it later without exposing its internals?" | The other half of undo. A Command records **what was done**. A Memento records **what the object looked like before**, so undo can put it back. | Not yet |
| 8 | **Chain of Responsibility** | "Several handlers might deal with a request. How do I avoid one big `if`/`else` that picks the handler?" | Once a request is an object, you can pass it along a line of handlers. Each handler either deals with the request or forwards it to the next one. | Not yet |
| 9 | **Iterator** | "How do I walk through a collection without knowing how it's stored?" | Moves from requests to structures. Iterator traverses a list, an array or a [Composite](app/src/main/java/com/frontalx/patterns/structural/composite/README.md) tree through one interface, without exposing which one it is. | Not yet |
| 10 | **Visitor** | "How do I add a new operation to every class in a structure without editing those classes?" | Iterator decides how to reach each element. Visitor decides what to do with each one. Through double dispatch, each element calls the visitor method for its own type, so a new operation (tax, shipping cost, export) is one new visitor class. | Not yet |
| 11 | **Interpreter** | "How do I represent and evaluate rules or expressions written in a small language?" | Combines the earlier pieces: the grammar is a Composite tree of expressions, and evaluation walks that tree, often with a Visitor. It is the least used and least asked pattern, so it comes last. | Not yet |

#### Stage 1: putting behaviour in its own object (steps 1–3)

Strategy and State have the same class diagram, and Template Method solves the same problem as Strategy, so interviews often ask how the three differ. Tell them apart by how the behaviour is supplied and who chooses it:

| Pattern | How behaviour is supplied | Who chooses it | When it can change |
|---|---|---|---|
| Strategy | Composition: the context holds a strategy object | The client | Any time at runtime |
| Template Method | Inheritance: a subclass overrides some steps | Whoever picks the subclass | Fixed once the object is created |
| State | Composition: the context holds a state object | The current state object | On every state transition |

#### Stage 2: objects talking to each other (steps 4–5)

In Observer, one subject broadcasts and its subscribers only listen. In Mediator, many objects both send and receive, all through one hub.

Observer is often called publish-subscribe, but interviewers may ask you to separate the two. In Observer, the subject keeps the list of observers and calls them directly. In publish-subscribe, a broker sits in between, so publishers and subscribers don't know about each other.

#### Stage 3: requests as objects (steps 6–8)

Command and Memento together give you undo/redo: Command for the action, Memento for the state before it. Chain of Responsibility then routes a request object through a series of handlers. Two comparisons come up often:

| Comparison | Difference |
|---|---|
| Command vs Strategy | A strategy is an interchangeable way to do one job. A command is one specific request that can be stored, queued, logged or undone. |
| Chain of Responsibility vs [Decorator](app/src/main/java/com/frontalx/patterns/structural/decorator/README.md) | Both link objects in a line. Every decorator runs and adds its behaviour. A chain can stop partway, because a handler that deals with the request doesn't have to forward it. |

#### Stage 4: walking a structure (steps 9–11)

These three build on the structural Composite pattern, so learn Composite first. Iterator traverses the structure, Visitor runs an operation on each element, and Interpreter evaluates a tree that represents a grammar.

#### Shorter path for interview prep

If time is short, learn Strategy, Template Method, State, Observer, Command and Chain of Responsibility, in that order. These six are the most-asked behavioral patterns, and in this order each still builds on the one before. Add Iterator if you expect Java collections questions (fail-fast iterators, `ConcurrentModificationException`). Know one example each for Mediator, Memento and Visitor. Interpreter rarely comes up.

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
| Structural | Adapter · Composite · Decorator · Facade · Proxy |
| Behavioral | Observer · State · Strategy · Template Method |
