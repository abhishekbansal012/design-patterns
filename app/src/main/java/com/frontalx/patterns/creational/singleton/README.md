# Singleton Pattern

**Category:** Creational | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md) | **Java concepts (`static`, `volatile`, class loaders):** [JAVA-CONCEPTS.md](JAVA-CONCEPTS.md)

## Intent

Make sure a class has exactly one instance, and give the whole application one well-known way to get it.

## Problem

Some objects should exist only once: a configuration holder, a connection pool, a cache, a logger. If any code can call `new`, nothing stops two parts of the program from creating two copies that drift apart, or from paying the creation cost twice.

## Solution

1. Make the constructor `private`, so no other class can call `new`.
2. Keep the single instance in a `private static` field.
3. Expose a `public static getInstance()` method that creates the instance the first time and returns the same one every time after that.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Singleton | Private constructor, static instance field, static access method | `SingleThreadedSingleton`, `NonSafeMultiThreadedSingleton`, `Singleton` |
| Client | Calls `getInstance()` instead of `new` | `SingleThreadDemo`, both `MultiThreadDemo` classes |

## Example in this repo

The package shows three versions side by side, so you can see why the thread-safe version exists.

| Package | Class | What it shows |
|---|---|---|
| `singlethread/` | `SingleThreadedSingleton` | Basic lazy singleton. Correct when only one thread uses it. |
| `multithread/` | `NonSafeMultiThreadedSingleton` | The same code used by two threads. Both threads can see `instance == null` and create two objects. **This class is broken on purpose.** |
| `threadsafesingleton/` | `Singleton` | Double-checked locking with a `volatile` field. Safe under concurrency, and it only takes the lock while the instance is being created. |

The `concepts/` package has demos for the Java features these classes depend on (`static`, `volatile`, class loading) and a holder-idiom singleton. [JAVA-CONCEPTS.md](JAVA-CONCEPTS.md) explains them.

Each `getInstance(String value)` takes a value. Only the first call's value is used; later values are ignored. The demos print that value so you can tell whether one instance or two were created.

## Run the demos

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.singlethread.SingleThreadDemo
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.multithread.MultiThreadDemo
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.threadsafesingleton.MultiThreadDemo
```

- `SingleThreadDemo` prints `FOO` twice. The second call asked for `BAR`, but it got the existing instance.
- The unsafe `MultiThreadDemo` usually prints the same value twice, but sometimes prints `FOO` and `BAR`, which means two instances were created. The race depends on thread timing, so run it several times to see it.
- The thread-safe `MultiThreadDemo` always prints the same value twice.

## Ways to implement a singleton in Java

| Approach | Lazy? | Thread-safe? | Notes |
|---|---|---|---|
| Eager: `private static final Singleton INSTANCE = new Singleton();` | No | Yes | Simplest. The JVM's class initialization makes it safe. |
| Lazy, no locking (`SingleThreadedSingleton`) | Yes | No | Fine for single-threaded code only. |
| `synchronized getInstance()` | Yes | Yes | Correct, but every call pays for the lock. |
| Double-checked locking with `volatile` (`Singleton`) | Yes | Yes | Locks only during creation. `volatile` is required. |
| Initialization-on-demand holder (Bill Pugh, `concepts/HolderSingleton`) | Yes | Yes | A static nested class holds the instance. No explicit locking. |
| `enum Singleton { INSTANCE; }` | No | Yes | Also resists reflection and serialization attacks. Recommended in *Effective Java*. |

## When to use

- Exactly one instance must exist, and many parts of the program need it.
- The object is expensive to create and can be shared safely: configuration, caches, thread pools, connection pools.

## When not to use

- When you only want a convenient global variable. Singletons hide dependencies and make unit tests harder, because you cannot easily swap in a fake.
- When a dependency injection container is available. Spring beans are singletons by default (one per application context), and they are easier to test.
- When the object holds mutable state that many threads change. A single shared instance then becomes a concurrency problem.

## Real-world examples

- `java.lang.Runtime.getRuntime()` returns the one `Runtime` for the JVM.
- `java.awt.Desktop.getDesktop()`.
- Spring's default bean scope, `singleton`.
