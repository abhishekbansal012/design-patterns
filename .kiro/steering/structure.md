---
inclusion: always
---

# Project Structure

This is a single-module Gradle project (`app`). All source code lives under the base package `com.frontalx.patterns`.

```
app/src/main/java/com/frontalx/patterns/
├── App.java                      # Gradle-generated entry point (Hello World)
├── creational/                   # each category folder has a README.md comparing its patterns
│   ├── abstractfactory/          # CloudResourceFactory → AWS/Azure/GCP factories
│   ├── builder/                  # Order + OrderBuilder
│   ├── factory/                  # NotificationFactory (Map of Suppliers)
│   ├── prototype/{clonableapproach,serializationapproach}/
│   └── singleton/{singlethread,multithread,threadsafesingleton,concepts}/
├── structural/{adapter,composite,decorator,facade}/
└── behavioral/{observer,state,strategy}/
app/src/test/java/com/frontalx/patterns/AppTest.java   # the only test
```

Spell the Prototype sub-package `clonableapproach` (no "e"), exactly as on disk, even though the JDK interface is `Cloneable`.

`app/bin/` holds IDE compiler output (`.class` files plus copied READMEs) and is gitignored. Never edit it or treat it as source. `build/`, `.gradle/` and `.idea/` are also generated.

## Pattern package layout

| Element | Role |
|---|---|
| `README.md` | Reference document (format below) |
| `INTERVIEW.md` | Interview and video guide, written to be spoken (format below) |
| Interface or abstract class | The pattern's abstraction (`Order`, `DocumentState`, `PaymentStrategy`, `CloudStorageService`) |
| Concrete classes | One public top-level type per file |
| Demo class with `main()` | Wires the roles together and prints the results |

Sub-packages hold either variants of the pattern (`prototype/clonableapproach`, `singleton/threadsafesingleton`) or demos of the Java features it relies on (`singleton/concepts`). Each sub-package has its own demo but no docs; the parent pattern's `README.md` and `INTERVIEW.md` cover it. Use `structural/decorator/` as the reference for a complete pattern package.

## Documentation format

| File | Required sections, in order |
|---|---|
| Pattern `README.md` | `# <Pattern> Pattern`, then the line `**Category:** <Category> \| **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)`, then `## Intent`, `## Problem`, `## Solution`, `## Structure` (table: Role \| Responsibility \| In this repo), `## Example in this repo`, `## Run the demo` (the `./gradlew run -PmainClass=...` command plus expected output), `## When to use`, `## When not to use`, `## Real-world examples` |
| Pattern `INTERVIEW.md` | `# <Pattern>: Interview and Video Guide`, then `## Quick revision` (bullets), `## The 30-second answer` (a quoted answer), `## Detailed explanation (video script)` (numbered `###` steps with `**Show:**` cues for the screen), `## Follow-up questions` (`**Q:**` / `A:` pairs), `## Often confused with` (comparison table) |
| Category `README.md` | Table with Pattern \| Question it answers \| Example in this repo \| Docs, then a section on how to tell the patterns apart |

- Add pattern-specific sections where they help (for example "The order of decorators matters" in Decorator).
- Name the repo's real classes in both documents, and copy numbers and output from an actual demo run, because the README and INTERVIEW repeat the same figures (for example ₹60,680 in Decorator).
- Link between documents with relative paths.

## Conventions for new code

- Place a new pattern at `<category>/<pattern>/`, where `<category>` is `creational`, `structural` or `behavioral`. Use all-lowercase package names with no separators (`abstractfactory`, `threadsafesingleton`), following Java convention.
- Add both `README.md` and `INTERVIEW.md` to every new pattern package.
- Give the demo class a `Demo` suffix (`StatePatternDemo`, `ECommerceCompositeDemo`, `VolatileDemo`), the most common suffix in the repo. Never use a `Test` suffix for a `main()` demo. `CloneableDeepCloneTest` is a demo in `src/main`, not a JUnit test.
- Put JUnit tests in `app/src/test/java` under the same package as the class under test.
- Indent with 4 spaces and indent continuation lines (wrapped expressions, chained builder calls) by 8, as the Java files in the repo do.
- Make fields `private`. Use `protected` only for state that subclasses need, such as `wrappedOrder` in `OrderDecorator`. Annotate interface implementations with `@Override`.
- Use `//` comments to explain pattern intent or why code is deliberately broken. The codebase has no Javadoc.

```java
// Correct: lowercase package, 4-space indent, Demo suffix, JDK only
package com.frontalx.patterns.structural.proxy;

public class ProxyPatternDemo {
    public static void main(String[] args) {
        ProductImage image = new ProductImageProxy("laptop.png"); // Loads lazily on first display
        image.display();
    }
}
```

```java
// Incorrect: capitalized package, Test-suffixed demo in src/main, external logger
package com.frontalx.patterns.structural.Proxy;

public class ProxyTest {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProxyTest.class);
}
```
