# Prototype Pattern

**Category:** Creational | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Create a new object by copying an existing one (the *prototype*) instead of building it from scratch, and let the object itself decide how to copy itself.

## Problem

Copying an object from the outside is harder than it looks:

- The copying code must know the object's concrete class, but often you only hold an interface.
- Some fields are `private`, so outside code can't read them.
- If the object refers to other mutable objects, such as an `Employee` with an `Address`, copying the references means the copy and the original share the same `Address`. Changing one changes the other.
- Some objects are expensive to create (loaded from a database or a file, or built with heavy computation), so building a second one from scratch is wasteful.

## Solution

Give the object a copy method (`clone()` or `deepClone()`). The object has access to its own private fields and knows which nested objects also need copying, so it is the right place for the copy logic.

## Shallow copy and deep copy

| | Shallow copy | Deep copy |
|---|---|---|
| Primitive fields and immutable objects (`int`, `String`) | Copied | Copied |
| References to mutable objects (`Address`) | Same object shared by copy and original | New copy of the nested object |
| Risk | Changing the clone's nested object also changes the original | None, the two are independent |

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Prototype | Declares the copy method | `Cloneable` (JDK marker interface), `Prototype` (custom interface with `deepClone()`) |
| Concrete prototype | Implements the copy, including nested objects | `Employee` in each sub-package |
| Nested object | Must also be copyable for a deep copy | `Address` in each sub-package |
| Client | Copies an existing object instead of calling `new` | `CloneableDeepCloneTest`, `DeepCloneDemo` |

## Example in this repo

The package shows two ways to deep-copy an `Employee` that holds an `Address`.

| Package | How it copies | Requirements |
|---|---|---|
| `clonableapproach/` | `Employee.clone()` calls `super.clone()` for a shallow copy, then replaces the address with `address.clone()`. | Every class in the object graph implements `Cloneable` and overrides `clone()`. |
| `serializationapproach/` | `Employee.deepClone()` writes the object to a byte array with `ObjectOutputStream` and reads it back with `ObjectInputStream`. | Every class in the object graph implements `Serializable`. |

The `Cloneable` approach is fast but must be written by hand for every nested mutable field. The serialization approach copies the whole graph automatically but is much slower, and it fails if any nested class isn't `Serializable`.

> `CloneableDeepCloneTest` is a `main()` demo, not a JUnit test.

## Run the demos

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.prototype.clonableapproach.CloneableDeepCloneTest
./gradlew run -PmainClass=com.frontalx.patterns.creational.prototype.serializationapproach.DeepCloneDemo
```

Expected output (the serialization demo prints `age=30` instead of `12`):

```
Original Employee: Employee{name='John Doe', age=12, address=Address{city='New York', country='USA'}}
Cloned Employee: Employee{name='John Doe', age=12, address=Address{city='Los Angeles', country='USA'}}
```

## When to use

- Creating an object is expensive, and you need many similar ones: copy a configured template and adjust a few fields.
- Code needs to copy objects it only knows through an interface.
- You keep a set of preconfigured "template" objects (for example, default product or document configurations) and hand out copies.

## When not to use

- Objects are cheap to create with a constructor or a builder.
- The object graph has circular references or resources such as open connections or file handles that can't be copied meaningfully.

## Alternatives to `Cloneable`

`Cloneable` has known design problems. It has no `clone()` method of its own, `Object.clone()` is `protected` and throws a checked exception, and it doesn't work well with `final` fields. *Effective Java* recommends a **copy constructor** (`new Employee(other)`) or a static copy factory (`Employee.copyOf(other)`) instead in most new code.

## Real-world examples

- `ArrayList.clone()`, `HashMap.clone()` (shallow copies) and `array.clone()`.
- Spring's `prototype` bean scope, which creates a new instance every time the bean is requested. The name comes from this pattern, although Spring creates the instance from a bean definition instead of copying one.
- Game engines and document editors that copy a configured template object.
