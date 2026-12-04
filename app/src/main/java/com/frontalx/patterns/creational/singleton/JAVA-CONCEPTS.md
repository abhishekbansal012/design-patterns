# Java Concepts Behind the Singleton

**Category:** Creational | **Pattern notes:** [README.md](README.md) | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

`threadsafesingleton/Singleton.java` is short, but it depends on three Java features: `static`, `volatile`, and class loading. This file explains each one, and the `concepts/` package has a runnable demo for each.

```java
public class Singleton {

    // static: one shared slot for the whole class. volatile: other threads see a fully built object
    private static volatile Singleton instance;

    public String value;

    private Singleton(String value) {
        this.value = value;
    }

    // static: callable on the class, before any Singleton object exists
    public static Singleton getInstance(String value) {
        Singleton result = instance;
        if (result != null) {
            return result;
        }
        // The lock is the Class object, which the class loader created
        synchronized (Singleton.class) {
            if (instance == null) {
                instance = new Singleton(value);
            }
            return instance;
        }
    }
}
```

| Concept | Where it appears | What goes wrong without it |
|---|---|---|
| `static` method | `getInstance` | The constructor is private, so there would be no way to get the first object. |
| `static` field | `instance` | A static method can't read instance fields, so the code would not compile. |
| `volatile` | `instance` | Another thread can see a reference to an object whose constructor hasn't finished. |
| `synchronized` | the block in `getInstance` | Two threads can both see `null` and create two objects. |
| Class loader | decides what "one per class" means | Two loaders each load their own `Singleton` class, so you get two instances. |

## 1. `static`

### What it means

A `static` member belongs to the class, not to any one object. There is exactly one copy, every caller shares it, and you can use it without creating an object first.

| | Instance member | Static member |
|---|---|---|
| Copies | One per object | One per class |
| Accessed through | An object: `invoice.getAmount()` | The class: `Invoice.getIssuedCount()` |
| Exists | While the object is alive | From when the class is loaded until it's unloaded |
| Can read | Instance and static members | Static members only |

### Why `Singleton` needs it

- **`getInstance` must be static.** The constructor is `private`, so outside code can't call `new Singleton(...)`. An instance method needs an object to be called on, but the only way to get an object is `getInstance`. A static method breaks that loop because you call it on the class: `Singleton.getInstance("FOO")`.
- **`instance` must be static.** A static method has no object attached, so it can't read instance fields. The field must also be one shared slot that every caller sees. Remove `static` from it and the code fails with "non-static variable cannot be referenced from a static context."

### Benefits

- **Shared state:** all objects and callers share one value, such as a counter or the single instance.
- **No object needed:** helpers that don't depend on object state can be called directly, like `Math.max(a, b)` or `Integer.parseInt("42")`.
- **Constants:** `static final` gives one fixed value for the whole program, such as `Math.PI` or `Invoice.GST_RATE`.
- **Factory methods:** a static method can decide how objects are created, like `List.of(...)` or `getInstance()`.
- **Memory:** a static field is stored once, while an instance field is stored again in every object.

### Costs

- Static state behaves like a global variable. Any code can change it, and it stays alive as long as the class is loaded.
- It's hard to replace with a fake in a unit test or to reset between tests.
- Static methods can't be overridden, so you lose polymorphism.

### Demo: `StaticDemo`

| Class | What it shows |
|---|---|
| `Invoice` | A static counter shared by all invoices, an instance field per invoice, a `static final` GST constant, and a static method that works with no object. |
| `StaticDemo` | Reads the counter before any invoice exists, creates three invoices, and shows each keeps its own number while the counter is shared. |

```text
Invoices issued before creating any: 0

INV-1: ₹50000.00 + 18% GST = ₹59000.00
INV-2: ₹20000.00 + 18% GST = ₹23600.00
INV-3: ₹1500.00 + 18% GST = ₹1770.00

Invoices issued after creating three: 3
```

## 2. `volatile`

### What it guarantees

1. **Visibility.** Without `volatile`, a thread may keep a field's value in a CPU register or cache and never see another thread's update. With `volatile`, every read sees the most recent write.
2. **Ordering (happens-before).** A write to a volatile field happens-before every later read of that field. Everything a thread wrote *before* the volatile write is visible to any thread that reads the new value. The compiler and CPU are not allowed to move those earlier writes after the volatile write.

These guarantees have held since Java 5 (JSR-133). Before Java 5, double-checked locking was broken even with `volatile`.

### Why `Singleton` needs it

This line looks like one step but runs as three:

```java
instance = new Singleton(value);
// 1. allocate memory for the object
// 2. run the constructor, which sets this.value
// 3. store the reference in instance
```

Without `volatile`, the JIT compiler or CPU may run step 3 before step 2. The first null check sits outside the lock, so another thread can then pick up a half-built object:

| Step | Thread A (inside the lock) | Thread B (no lock) |
|---|---|---|
| 1 | Allocates memory | |
| 2 | Stores the reference in `instance` (moved up by reordering) | |
| 3 | | Reads `instance`, sees non-null, returns it |
| 4 | | Reads `value` and gets `null` |
| 5 | Runs the constructor, sets `value` | |

`volatile` forbids that reordering. If a thread sees `instance` as non-null, it also sees every write the constructor made.

The local variable `result` is a small speed-up. Once the instance exists, each call reads the volatile field once instead of twice. Volatile reads cost a little more than normal reads.

### Why the JIT is allowed to reorder

The JIT compiler (and the CPU itself) reorder instructions constantly for performance — out-of-order execution, store buffers, write combining. The JMM formalises this as a rule: two operations can be reordered unless a *happens-before* relationship exists between them.

Without `volatile`, there is no happens-before between Thread A's constructor write and Thread B's read. So the JIT is legally allowed to promote step 3 above step 2:

```
Thread A actually executes:
  1. Allocate memory
  3. Store reference into `instance`   ← promoted above step 2
  2. Run constructor, set this.value
```

Thread B reads `instance` between steps 3 and 2 on Thread A's timeline. The reference is real and non-null, but the fields still hold their default values (`null`, `0`, `false`).

### What `volatile` actually prevents

`volatile` inserts a **memory barrier** (also called a fence). Specifically, a *StoreStore* barrier before the volatile write and a *LoadLoad* barrier after the volatile read:

```
Thread A writes:
  [StoreStore barrier]
  store reference into volatile `instance`
  → all prior stores (the constructor writes) are flushed before this

Thread B reads:
  load volatile `instance`
  [LoadLoad barrier]
  → all subsequent loads see the values that were flushed above
```

So if Thread B reads `instance` and gets a non-null value, the JMM guarantees it also sees everything Thread A wrote before that volatile store — including every field set by the constructor.

> **One-line mental model:** `volatile` doesn't just ensure the *value* of a field is visible — it ensures everything written *before* the volatile write is also visible to anyone who reads the new value.

### Why the first null check is the dangerous one

The double-checked locking pattern has two null checks:

```java
if (instance == null) {                    // outside the lock — no memory ordering without volatile
    synchronized (Singleton.class) {
        if (instance == null) {            // inside the lock — safe
            instance = new Singleton(value);
        }
    }
}
```

The check inside `synchronized` is safe — the lock itself establishes happens-before. The check *outside* the lock has no happens-before relationship with Thread A's write, so Thread B can read a stale or partially-visible value. That is why removing `volatile` and keeping only `synchronized` does not fix the problem.

### Why this is almost impossible to trigger in a demo

The half-built object window is tiny — just the nanoseconds between Thread A writing the reference and finishing the constructor. On x86, the hardware memory model is relatively strong and the reordering often doesn't manifest. It's more likely on ARM or PowerPC, which have weaker memory models. The JIT also behaves differently with and without `-server` mode.

This makes it a Heisenbug: it disappears under a debugger or on a development machine, then surfaces under load on a different CPU architecture or after the JIT warms up. The `VolatileDemo` notes below explain why the demo can't demonstrate this specific race.

### Can `synchronized` alone replace `volatile`?

No. The two keywords solve different problems — removing either one breaks the pattern.

`synchronized` establishes happens-before only between threads that **both acquire the same lock**. Thread B reads `instance` in the first null check without ever acquiring the lock, so Thread A's guarantee doesn't reach it:

```java
if (instance == null) {              // Thread B reads here — no lock held, no happens-before
    synchronized (Singleton.class) { // Thread A wrote here — under a lock
        if (instance == null) {
            instance = new Singleton(value);
        }
    }
}
```

Thread A's lock release happens-before Thread B's lock *acquisition* — but if `instance != null`, Thread B never acquires the lock at all. It reads the field and returns with no memory ordering guarantee.

| Concern | Solved by |
|---|---|
| Only one thread creates the object | `synchronized` |
| The created object is fully visible to threads that skip the lock | `volatile` |

**To drop `volatile`**, the first null check must move inside the lock too:

```java
// No volatile — correct, but every call acquires the lock
public static Singleton getInstance(String value) {
    synchronized (Singleton.class) {
        if (instance == null) {
            instance = new Singleton(value);
        }
        return instance;
    }
}
```

This is correct but defeats the purpose of double-checked locking. Every call now pays for a lock acquisition even after the instance exists.

**To avoid both `volatile` and `synchronized` in your code**, use the holder idiom (see [Class loaders](#3-class-loaders)). It piggybacks on the JVM's own class-initialization lock:

```java
private static class Holder {
    // JVM runs this exactly once, under its own lock, before any thread can read INSTANCE
    private static final Singleton INSTANCE = new Singleton();
}

public static Singleton getInstance() {
    return Holder.INSTANCE; // no volatile, no synchronized in your code
}
```

The tradeoff is that `getInstance` can't accept a parameter. `threadsafesingleton/Singleton` takes a `value` argument, which is why it uses double-checked locking with `volatile` instead of the holder idiom.

### What `volatile` doesn't do

It doesn't make compound operations atomic. `count++` is three steps (read, add, write), and two threads can read the same value and both write `value + 1`:

```java
private volatile int count;
count++;   // still a race
```

That's why `Singleton` still needs `synchronized`. "Check for null, then create" is a compound action and must run as one unit.

| Tool | Visibility | Makes compound actions atomic | Blocks other threads |
|---|---|---|---|
| `volatile` | Yes | No | No |
| `synchronized` | Yes | Yes, for the code inside the block | Yes |
| `AtomicInteger` and friends | Yes | Yes, for their own methods such as `incrementAndGet` and `compareAndSet` | No |

Use `volatile` for a single field that one thread writes and others read, such as a stop flag or a reference to a fully built object.

### Demo: `VolatileDemo`

| Class | What it shows |
|---|---|
| `NonVolatileOrderPoller` | A background thread that polls until `running` becomes `false`. The field is not volatile. **This class is broken on purpose.** |
| `VolatileOrderPoller` | The same poller with `volatile boolean running`. |
| `OrderCounter` | Counts orders with a `volatile int` and with an `AtomicInteger`. |
| `VolatileDemo` | Stops each poller from the main thread, then has two checkout threads record 1,000,000 orders each. |

```text
1. Visibility without volatile
  Still running 1 second after stop(). It never saw running = false.

2. Visibility with volatile
  Poller saw the stop signal after 1090691126 polls

3. volatile does not make ++ atomic
  Expected:       2000000
  volatile int:   1325759 (lost 674241 updates)
  AtomicInteger:  2000000
```

- The poll count and the number of lost updates change on every run.
- Part 1 depends on the JIT compiler caching `running`. It usually does on HotSpot, but the Java Memory Model only *allows* the bug, it doesn't promise it. If the non-volatile poller stops, run the demo again. The stuck poller is a daemon thread, so it doesn't keep the JVM running.
- The poller loops only increment a counter. Calls such as `System.out.println` or `Thread.sleep` inside the loop usually hide the bug, which makes it look fixed when it isn't.
- The half-built-object problem from double-checked locking is real but almost impossible to trigger on demand, so this file explains it instead of demonstrating it.

## 3. Class loaders

### What a class loader does

A class loader finds a class's bytecode, usually a `.class` file on the classpath or inside a JAR, and turns it into a `Class` object in memory. The JVM doesn't load every class at startup. It loads each class the first time the code needs it.

### The built-in loaders

| Loader | Loads | Example |
|---|---|---|
| Bootstrap | Core JDK classes in `java.base` | `String`, `Object`, `HashMap` |
| Platform | Other JDK modules | `java.sql.Connection` |
| Application (system) | Your classpath | `Singleton`, `Invoice` |

Before Java 9 the platform loader was called the extension loader. The bootstrap loader is native code, so `String.class.getClassLoader()` returns `null`.

### Parent delegation

When a loader is asked for a class, it asks its parent first and searches its own locations only if the parent can't find the class. A request for `java.lang.String` always ends at the bootstrap loader. This stops your code from replacing core classes with its own `java.lang.String`, and it means each class is normally loaded once.

### Loading, linking, initialization

1. **Loading:** the loader reads the bytes and creates the `Class` object.
2. **Linking:**
   - *Verification* checks that the bytecode is valid and safe to run.
   - *Preparation* allocates static fields and sets them to default values (`null`, `0`, `false`). This is why `instance` starts as `null` without `= null`.
   - *Resolution* replaces symbolic references to other classes with direct ones.
3. **Initialization:** the JVM runs static field assignments and `static { }` blocks in source order.

Initialization happens on the first *active use* of the class:

- creating an object with `new`
- calling a static method
- reading or writing a static field. Reading a compile-time constant such as `static final double GST_RATE = 0.18` doesn't count, because the compiler copies the value into the caller.
- initializing a subclass
- some reflection calls, such as `Class.forName("...")`
- starting the class as the program's main class

Writing `Singleton.class` or declaring a variable of type `Singleton` does not initialize the class.

The JVM initializes each class **exactly once**, and it holds a lock while doing it. Any other thread that needs the class waits until initialization finishes.

### Why initialization matters for singletons

Because initialization runs once under a JVM lock, a static nested class gives you a lazy, thread-safe singleton with no `volatile` and no `synchronized` in your code. This is the initialization-on-demand holder idiom, shown in `concepts/HolderSingleton`:

```java
public class HolderSingleton {
    private HolderSingleton() {}

    // The JVM initializes Holder only when getInstance() first reads Holder.INSTANCE
    private static class Holder {
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

`threadsafesingleton/Singleton` can't use this idiom because `getInstance(String value)` takes an argument, and a static initializer has no way to receive one. Double-checked locking is the right choice when creation needs a value supplied at runtime.

### One singleton per class loader

The JVM identifies a class by its name **plus** the loader that defined it. If two loaders each load `Singleton` from their own copy of the class files, the JVM treats them as two unrelated classes. Each has its own static `instance` field and its own `Singleton.class` lock object, so you get two singletons.

This happens in:

- **Application servers** such as Tomcat, which give each web app its own loader. Tomcat checks a web app's own classes before shared ones, so a `Singleton` packaged inside two WAR files exists twice.
- **Plugin systems**, which isolate plugins from each other with separate loaders.
- **Hot-reload tools**, which load changed classes through a new loader without restarting the JVM.

It also explains the confusing error `ClassCastException: Singleton cannot be cast to Singleton`. The names match, but the loaders differ.

### Custom class loaders

You can subclass `ClassLoader` or use `URLClassLoader` to load bytecode from a location other than the classpath, such as a plugin folder, a network location, or an encrypted file. Ordinary application code rarely needs one, but frameworks and servers rely on them.

### Demo: `ClassLoaderDemo`

| Class | What it shows |
|---|---|
| `HolderSingleton` | The holder idiom. Its `static { }` blocks and constructor print when the JVM runs them, so you can see when each class is initialized. |
| `ClassLoaderDemo` | Part 1 prints which loader loaded which class. Part 2 shows lazy, one-time initialization with four threads. Part 3 loads `threadsafesingleton.Singleton` through two extra `URLClassLoader`s whose parent is the platform loader, so neither can delegate to the app loader. |

```text
1. Which loader loaded which class
  java.lang.String     -> bootstrap
  java.sql.Connection  -> platform
  Singleton (our code) -> app
  Parent chain:          app -> platform -> bootstrap

2. Classes are initialized lazily, once, under a JVM lock
  Calling a static method that doesn't touch Holder:
  [JVM] HolderSingleton class initialized
  HolderSingleton: lazy, thread-safe, no locks in our code
  Four threads call getInstance() at the same time:
  [JVM] Holder class initialized
  [JVM] HolderSingleton constructor runs
  All four threads got the same instance: true

3. Two class loaders give two singletons
  plugin-A instance value: FOO
  plugin-B instance value: BAR
  app      instance value: BAZ
  Same class name? true
  Same class?      false
  Casting plugin-A's instance to the app's Singleton throws ClassCastException:
    class ...Singleton cannot be cast to class ...Singleton (... loader 'plugin-A' @4e25154f; ... loader 'app')
```

- In part 2, `HolderSingleton` is initialized by the first static call, but `Holder` waits until `getInstance()`. The constructor prints once even though four threads asked at the same time.
- In part 3, `Singleton.getInstance` was called three times with three values, and all three values survived. Each loader has its own `Singleton` class with its own static `instance`. The exception message is shortened here; the real one includes the full package name.

## Run the demos

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.concepts.StaticDemo
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.concepts.VolatileDemo
./gradlew run -PmainClass=com.frontalx.patterns.creational.singleton.concepts.ClassLoaderDemo
```
