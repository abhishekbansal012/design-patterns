# design-patterns

Gang of Four design patterns in plain Java 17. Each pattern is a small package with a runnable demo based on a realistic business scenario (e-commerce orders, payments, notifications, cloud resources), a README that explains it, and an interview and video guide.

Design patterns are reusable solutions to common software design problems. They provide best practices and standard approaches for structuring code to improve maintainability, scalability, and flexibility.

## Why Use Design Patterns?

1. Improves Code Reusability
   - Patterns provide tried-and-tested solutions that can be used across different projects.
2. Enhances Code Maintainability
   - Following standard patterns makes it easier to modify and extend code in the future.
3. Improves Code Readability
   - Patterns establish a common vocabulary among developers, making communication more efficient.
4. Reduces Code Complexity
   - Helps avoid reinventing the wheel by providing structured approaches to problem-solving.

## Types of Design Patterns

Design patterns are categorized into three main types. Each category has its own overview page that compares its patterns.

### 1. [Creational Patterns](app/src/main/java/com/frontalx/patterns/creational/README.md)

Focus on object creation mechanisms to improve flexibility and reuse.

| Pattern | Summary | Docs |
|---|---|---|
| Singleton | Ensures only one instance of a class exists. | [README](app/src/main/java/com/frontalx/patterns/creational/singleton/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/creational/singleton/INTERVIEW.md) |
| Factory | Creates objects without the caller naming their concrete classes. The repo shows a Simple Factory, and the guide also explains the GoF Factory Method. | [README](app/src/main/java/com/frontalx/patterns/creational/factory/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/creational/factory/INTERVIEW.md) |
| Abstract Factory | Creates families of related objects without specifying their concrete classes. | [README](app/src/main/java/com/frontalx/patterns/creational/abstractfactory/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/creational/abstractfactory/INTERVIEW.md) |
| Builder | Builds a complex object step by step, separating construction from the finished object. | [README](app/src/main/java/com/frontalx/patterns/creational/builder/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/creational/builder/INTERVIEW.md) |
| Prototype | Creates new objects by copying an existing object. | [README](app/src/main/java/com/frontalx/patterns/creational/prototype/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/creational/prototype/INTERVIEW.md) |

### 2. [Structural Patterns](app/src/main/java/com/frontalx/patterns/structural/README.md)

Help compose classes and objects to form larger structures.

| Pattern | Summary | Docs |
|---|---|---|
| Adapter | Allows incompatible interfaces to work together. | [README](app/src/main/java/com/frontalx/patterns/structural/adapter/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/structural/adapter/INTERVIEW.md) |
| Composite | Organizes objects into tree structures to represent hierarchies. | [README](app/src/main/java/com/frontalx/patterns/structural/composite/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/structural/composite/INTERVIEW.md) |
| Decorator | Adds new functionality to objects at runtime by wrapping them. | [README](app/src/main/java/com/frontalx/patterns/structural/decorator/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/structural/decorator/INTERVIEW.md) |
| Facade | Provides a simplified interface to a complex system. | [README](app/src/main/java/com/frontalx/patterns/structural/facade/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/structural/facade/INTERVIEW.md) |
| Proxy | Provides a stand-in for another object to control access to it, such as caching its results. | [README](app/src/main/java/com/frontalx/patterns/structural/proxy/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/structural/proxy/INTERVIEW.md) |

### 3. [Behavioral Patterns](app/src/main/java/com/frontalx/patterns/behavioral/README.md)

Focus on communication between objects.

| Pattern | Summary | Docs |
|---|---|---|
| Observer | Defines a dependency between objects so that changes in one trigger updates in others. | [README](app/src/main/java/com/frontalx/patterns/behavioral/observer/README.md) · Interview guide not written yet |
| State | Allows an object to alter its behavior based on its state. | [README](app/src/main/java/com/frontalx/patterns/behavioral/state/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/behavioral/state/INTERVIEW.md) |
| Strategy | Defines a family of algorithms and allows selecting one at runtime. | [README](app/src/main/java/com/frontalx/patterns/behavioral/strategy/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/behavioral/strategy/INTERVIEW.md) |
| Template Method | Defines the steps of an algorithm once in a base class and lets subclasses fill in some of them. | [README](app/src/main/java/com/frontalx/patterns/behavioral/templatemethod/README.md) · [Interview](app/src/main/java/com/frontalx/patterns/behavioral/templatemethod/INTERVIEW.md) |

## Interview and video guides

Each pattern folder has two documents:

- **`README.md`** is the reference: intent, problem, solution, the pattern's roles mapped to the classes in this repo, how to run the demo, its output, and when to use the pattern or avoid it.
- **`INTERVIEW.md`** is meant to be spoken. It has quick-revision bullets, a 30-second answer, a section-by-section explanation with notes on what to show on screen, likely follow-up questions with answers, and a table of patterns it is often confused with.

### If an interviewer asks "What are design patterns?"

> "Design patterns are named, proven solutions to problems that keep coming up in object-oriented design. The best-known set is the 23 patterns from the Gang of Four book, grouped into three categories. Creational patterns control how objects are created, like Singleton, Factory and Builder. Structural patterns control how objects are combined, like Adapter, Decorator and Facade. Behavioral patterns control how objects share work and communicate, like Strategy, State and Observer. The real value is a shared vocabulary: if I say 'this is a decorator', another developer knows the structure without reading every line. I use them when the problem actually calls for one, not to add structure for its own sake."

## Running a Demo

Each pattern has a demo class with a `main()` method. Pass its fully qualified name to Gradle:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.behavioral.observer.ObserverPatternDemo
```

Add `-q` to hide Gradle's own progress output and see only the demo's output. Each pattern's README lists its exact command.

Run `./gradlew build` to compile everything and run the tests.
