# Singleton: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Singleton guarantees one instance of a class and one global way to reach it.
- **Category:** Creational, because it controls how an object gets created.
- **Three rules:** private constructor, private static instance field, public static `getInstance()`.
- **Problem it solves:** shared resources such as config, caches and pools must not be duplicated.
- **Main risk:** lazy creation is a check-then-act race. Two threads can both see `null` and create two instances.
- **Fix in this repo:** double-checked locking with a `volatile` field.
- **Why `volatile`:** without it, another thread can see a non-null reference to an object whose constructor has not finished.
- **Better options in Java:** the holder-class idiom, or an `enum` with one constant.
- **Ways to break it:** reflection, serialization, cloning, multiple class loaders.
- **Downside:** global state, hidden dependencies, hard to mock in tests. Prefer dependency injection when available.
- **Seen in:** `Runtime.getRuntime()`, Spring's default bean scope.

## The 30-second answer

> "Singleton is a creational pattern that makes sure a class has only one instance and gives everyone the same access point to it. I make the constructor private, keep the instance in a static field, and return it from a static `getInstance()` method. The tricky part is concurrency: a lazy singleton can be created twice if two threads call `getInstance()` at the same time. In my repo I show that race, then fix it with double-checked locking and a `volatile` field. In real projects I usually let Spring manage singletons, or use an enum, because a hand-written singleton is global state and is hard to test."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the `singleton` folder.

"Singleton is probably the first design pattern most people learn, and it is also one of the most misused. Interviewers like it because a two-line answer is easy, while the follow-ups on thread safety and on how to break it show how well you know Java. In this video I'll build it in three steps: a basic version, a version that breaks under multiple threads, and a thread-safe version."

### 2. The problem

"Some objects should exist only once in an application. Think of an application configuration object, a database connection pool, or an in-memory cache. If two parts of the code each create their own connection pool, you open twice as many connections as you planned. If two parts each load their own config, one of them may end up with stale values. So we need a class that refuses to be created more than once, and that everyone can still reach easily."

### 3. The idea

**Show:** the three rules as bullets.

"The pattern comes down to three rules. First, the constructor is private, so nobody outside the class can call `new`. Second, the class keeps its own single instance in a private static field. Third, it exposes a public static method, usually called `getInstance()`, which creates the instance the first time and returns that same instance on every later call."

### 4. Basic version: `SingleThreadedSingleton`

**Show:** `singlethread/SingleThreadedSingleton.java`, then `SingleThreadDemo.java`.

"Here is the simplest version. The constructor is private. `getInstance` checks whether `instance` is null. If it is, it creates the object, and either way it returns it. This is called lazy initialization, because nothing is created until someone first asks for it.

The demo calls `getInstance("FOO")` and then `getInstance("BAR")`. Both lines print `FOO`. The second call did not create a new object. It got the one created by the first call, so the `BAR` value was ignored. In a single-threaded program this is all you need."

### 5. Breaking it with threads: `NonSafeMultiThreadedSingleton`

**Show:** `multithread/NonSafeMultiThreadedSingleton.java`, then run `multithread/MultiThreadDemo` several times.

"Now look at what happens with two threads. This class has exactly the same code, but the demo starts two threads, one asking for `FOO` and one asking for `BAR`, at the same moment.

The problem is the `if (instance == null)` check. Checking and then creating are two separate steps. Thread one checks and sees null. Before it assigns the new object, thread two also checks and also sees null. Now both threads create an instance, and we have two singletons. This bug is called a check-then-act race condition.

When I run it, most runs print the same value twice. Every few runs, it prints `FOO` and `BAR`, and that is two different objects. That is what makes the bug dangerous: it passes most of the time, and it can't be reproduced on demand."

### 6. The fix: double-checked locking in `Singleton`

**Show:** `threadsafesingleton/Singleton.java`.

"The simplest fix is to make `getInstance` synchronized, but then every call takes a lock, even years after the object was created. Double-checked locking avoids that cost.

Walk through the method. First it reads the field into a local variable `result`. If it is not null, it returns right away without any lock, and that is the fast path almost every call takes. Only if it is null does it enter a `synchronized` block on the class. Inside the lock it checks a second time, because another thread may have created the instance while we were waiting for the lock. That second check is where the name double-checked locking comes from.

The field is marked `volatile`, and that part is required. Creating an object involves allocating memory, running the constructor, and assigning the reference. Without `volatile`, the JVM and CPU are allowed to reorder those steps, so another thread could see a non-null `instance` whose constructor hasn't finished yet. `volatile` forbids that reordering and makes sure every thread sees the fully built object. The local variable `result` is a small optimization: in the common case we read the volatile field only once.

Running this demo many times always prints the same value twice."

### 7. Other ways to write it

**Show:** a table or short snippets of the holder idiom and the enum.

"Double-checked locking is what interviewers usually ask about, but Java has two simpler options.

The first is the holder idiom. You put the instance in a private static nested class. The JVM doesn't load that nested class until `getInstance` touches it, and class loading is thread-safe by definition, so you get lazy and thread-safe creation without writing any locking code.

The second is an enum with a single constant, `INSTANCE`. Joshua Bloch recommends this in *Effective Java*. The JVM guarantees one instance per enum constant, and it also protects you from reflection and serialization creating extra copies."

### 8. When not to use it

"Singleton is easy to overuse. It is really a global variable with a nicer name. Any class that calls `getInstance()` has a hidden dependency that you can't see from its constructor, and in a unit test you can't easily swap the real object for a fake one.

In a Spring application, beans are singletons by default, so you get one shared instance and you can still inject it and mock it in tests. That's usually the better choice. I reach for a hand-written singleton only when there is no container and the object really must be unique."

### 9. Wrap-up

"To summarize: a private constructor, a static instance and a static accessor. Lazy creation needs care with threads, so use double-checked locking with `volatile`, the holder idiom, or an enum. And before writing one, ask whether dependency injection would solve the same problem with less global state."

## Follow-up questions

**Q: Why is `volatile` needed in double-checked locking?**
A: Without it, the write to `instance` can be reordered with the writes in the constructor. Another thread could read a non-null reference to a half-built object and skip the lock. `volatile` sets up a happens-before relationship, so a thread that sees the reference also sees the fully constructed object.

**Q: Why check for null twice?**
A: The first check avoids the lock once the instance exists. The second check, inside the lock, handles the case where another thread created the instance while this thread was waiting to acquire the lock.

**Q: How can a singleton be broken, and how do you defend it?**
A:
- *Reflection* can call the private constructor with `setAccessible(true)`. Defend it by throwing an exception in the constructor if an instance already exists, or use an enum.
- *Serialization:* deserializing creates a new object. Add a `readResolve()` method that returns the existing instance, or use an enum.
- *Cloning:* don't implement `Cloneable`, or override `clone()` to throw.
- *Multiple class loaders:* each loader gets its own copy of the static field. This mostly matters in application servers.

**Q: Singleton or a class with only static methods?**
A: A singleton is an object. It can implement an interface, be passed as a parameter, be created lazily and be replaced by another implementation. A static utility class can do none of that. Use static methods for stateless helpers like `Math`, and a singleton when you need one shared object with state or behavior behind an interface.

**Q: Is a Spring singleton the same as a GoF singleton?**
A: No. A GoF singleton is one instance per class loader, enforced by the class itself with a private constructor. A Spring singleton is one instance per application context, enforced by the container. The class itself has a normal constructor, so you can still create it with `new` in a test.

**Q: Is Singleton an anti-pattern?**
A: It can be. It adds global state, hides dependencies and makes the class responsible both for its work and for its own lifecycle. It's still reasonable for things that really are unique and stateless or read-only. In most applications, dependency injection gives you the same single instance without those drawbacks.

**Q: In this repo, `getInstance(String value)` takes a parameter. Is that a good idea?**
A: Not really. Only the first caller's value is used, and later values are silently ignored, which can surprise callers. Here it exists to make the demo visible. In real code a singleton's configuration should come from one place, such as a config file read in the constructor.

## Often confused with

| Pattern or idea | Difference |
|---|---|
| Static utility class | Has no instance and no polymorphism. Singleton is a real object. |
| Spring singleton scope | One per container, managed from outside the class. GoF singleton is one per class loader and enforced inside the class. |
| Flyweight | Shares *many* instances keyed by their state. Singleton has exactly one. |
| Monostate | Many instances that share static fields. Singleton has one instance. |
