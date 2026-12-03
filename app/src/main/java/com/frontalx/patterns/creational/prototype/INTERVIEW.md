# Prototype: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Prototype creates new objects by copying an existing one, and the object itself knows how to copy itself.
- **Category:** Creational.
- **Problems it solves:** copying from outside requires the concrete class and private fields, and rebuilding expensive objects from scratch is wasteful.
- **Shallow copy:** nested objects are shared between the original and the copy.
- **Deep copy:** nested mutable objects are copied too, so the original and the copy are independent.
- **Approach 1 (`Cloneable`):** `super.clone()` for a shallow copy, then clone each mutable field by hand.
- **Approach 2 (serialization):** write to bytes and read back. Automatic and deep, but slow, and every class must be `Serializable`.
- **Fields that need no copying:** primitives and immutable objects like `String`.
- **`Cloneable` criticism:** a marker interface with no method, a `protected` `Object.clone()` and a checked exception. A copy constructor is often better.
- **Seen in:** `ArrayList.clone()`, `array.clone()`, copying template objects.

## The 30-second answer

> "Prototype means creating an object by copying an existing one instead of constructing it from scratch. It's useful when construction is expensive, or when you only know the object through an interface. The key decision is shallow versus deep copy. A shallow copy shares nested objects, so changing the copy's address would change the original's too. In my repo, an `Employee` has an `Address`, and I show two deep-copy approaches. One uses `Cloneable`: call `super.clone()`, then clone the address. The other uses serialization: write the object to bytes and read it back. The first is fast but manual, and the second is automatic but slower."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the `prototype` folder with its two sub-packages.

"Prototype is the 'copy and paste' pattern. Instead of calling `new` and setting every field again, you ask an existing object for a copy of itself. It sounds trivial, but interviewers use it to test whether you understand shallow and deep copies, which cause real bugs in production code."

### 2. The problem

"Say we have an `Employee` with a name, an age and an `Address`. We want a second employee that starts out identical.

If we copy it from the outside, we need to know its exact class, we need access to all its fields, including private ones, and we have to know which fields are objects that also need copying. If the object came from an expensive database query or a big configuration step, rebuilding it from scratch also wastes time.

So the pattern moves the copy logic into the object itself. It can see its own private fields, and it knows its own structure."

### 3. Shallow copy and deep copy

**Show:** the shallow/deep table from the README, or a diagram with two `Employee` boxes pointing at one `Address` box.

"This is the most important idea in the video. A *shallow* copy creates a new `Employee`, but copies the address field as a reference. Both employees now point to the *same* `Address` object. If I change the city through the copy, the original's city changes too, and that's usually a bug.

A *deep* copy also creates a new `Address`. Now the two employees are completely independent.

Primitives like `age` are always copied by value. A `String` like `name` can safely be shared, because strings are immutable. Only mutable nested objects, like `Address`, need extra work."

### 4. Approach 1: `Cloneable`

**Show:** `clonableapproach/Address.java`, then `clonableapproach/Employee.java`.

"Java's built-in way is the `Cloneable` interface. It has no methods. It's a marker that tells `Object.clone()` that copying is allowed. Without it, `clone()` throws `CloneNotSupportedException`.

`Address` implements `Cloneable`, and its `clone()` just calls `super.clone()`. That's enough, because its fields are strings.

`Employee` is more interesting. Its `clone()` first calls `super.clone()`, which produces a shallow copy: same name, same age, and the *same* address reference. The next line is what makes it deep: `cloned.address = address.clone()`. We replace the shared reference with a fresh copy of the address. Now the two employees no longer share anything mutable.

The weakness: this is manual. If someone later adds a `List<Project>` field and forgets to clone it here, we're back to a shallow copy for that field, and the compiler won't warn us."

**Show:** `CloneableDeepCloneTest.java`, then run it.

"The demo creates John Doe in New York, clones him, gives the clone a Los Angeles address, and prints both. The original still shows New York and the clone shows Los Angeles."

### 5. Approach 2: serialization

**Show:** `serializationapproach/Prototype.java`, then `serializationapproach/Employee.java`.

"The second approach avoids that manual work. The `Prototype` interface extends `Serializable` and declares `deepClone()`.

Inside `deepClone()`, the employee writes itself to a byte array with `ObjectOutputStream`, then reads those bytes back with `ObjectInputStream`. Deserialization always builds new objects for the entire object graph, so the result is a deep copy of everything, automatically.

The catch is that every class in the graph must implement `Serializable`, which is why `Address` does here. Serialization is also much slower than `clone()`, and it creates a lot of temporary objects. So I'd use it for occasional copies of complex graphs, not in a hot loop."

**Show:** `DeepCloneDemo.java`, then run it.

"The demo does the same thing as before and prints the same result."

### 6. A better alternative in modern Java

"`Cloneable` is widely considered a flawed design. The interface has no `clone()` method, `Object.clone()` is `protected` and throws a checked exception, and it doesn't work with `final` fields. Joshua Bloch, in *Effective Java*, recommends a copy constructor instead, like `new Employee(otherEmployee)`, where you copy each field explicitly. It's the same Prototype idea, without the odd mechanics. Mentioning this in an interview shows you know the pattern is about the *idea* of copying, not about one Java interface."

### 7. When to use it

"Use Prototype when creating an object is expensive and you need many similar ones. For example, a fully configured report template, a product with default settings, or a game character loaded from a file: build one, keep it as a template, and hand out copies. Don't use it when a constructor or builder is cheap and clear."

### 8. Wrap-up

"To summarize: Prototype copies instead of constructing. Always decide between shallow and deep copies. In Java you can deep-copy with `Cloneable` plus manual cloning of nested fields, with serialization, or, often best, with a copy constructor."

## Follow-up questions

**Q: What does `super.clone()` actually do?**
A: `Object.clone()` allocates a new object of the same runtime class and copies every field value bit for bit. Primitives are duplicated, and references are copied as references, which gives a shallow copy. It doesn't call any constructor.

**Q: Why is `Cloneable` called a marker interface?**
A: It declares no methods. It only signals to `Object.clone()` that copying is allowed. If a class calls `super.clone()` without implementing it, the call throws `CloneNotSupportedException`.

**Q: How do you prove that a clone is deep?**
A: Change a field *inside* the nested object through the clone, for example `clonedAddress.setCity("Los Angeles")`, and check that the original's city hasn't changed. Replacing the whole reference with `setAddress(new Address(...))` doesn't prove it, because that would leave the original untouched even with a shallow copy.

**Q: Why don't `String` fields need deep copying?**
A: `String` is immutable. Nobody can change a shared string, so sharing it is safe. The same goes for `Integer`, `LocalDate` and other immutable types.

**Q: What are the downsides of deep copy through serialization?**
A: It's slow, every class must be `Serializable`, `transient` fields are lost, and it can break with classes you don't control. It does handle complex graphs, including circular references, automatically.

**Q: Copy constructor or `clone()`?**
A: Usually a copy constructor. It's explicit, works with `final` fields, needs no casting or checked exception, and doesn't rely on the `Cloneable` marker. `clone()` is still fine for arrays, where it's the simplest way to copy.

**Q: How does Prototype differ from Spring's prototype scope?**
A: Spring's `prototype` scope means "create a new bean instance on each request", and it does that by constructing a new object, not by copying one. The name is borrowed, but the mechanism is different.

## Often confused with

| Pattern or idea | Difference |
|---|---|
| Factory / Builder | Create objects from scratch. Prototype copies an existing object. |
| Copy constructor | Same goal as Prototype, implemented with a constructor instead of `clone()`. Often preferred in Java. |
| Spring prototype scope | A new instance per request, created by construction rather than copying. |
| Memento | Also copies an object's state, but to restore it later (undo), not to create new objects. |
