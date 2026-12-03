---
inclusion: always
---

# Tech Stack

## Runtime & build

| Item | Value |
|---|---|
| Language | Java 17, pinned via Gradle toolchain (the foojay resolver auto-downloads the JDK) |
| Build | Gradle 8.10.1 through the wrapper, Groovy DSL (`settings.gradle`, `app/build.gradle`) |
| Plugin | `application`. Main class defaults to `com.frontalx.patterns.App` (prints "Hello World!") and is overridden with `-PmainClass` |
| Dependencies | None. `gradle/libs.versions.toml` is an empty version catalog |
| Tests | JUnit Jupiter 5.10.3 via `testing.suites.test` |
| Gradle properties | parallel builds and build cache enabled |

The project has no linter, formatter, CI pipeline, logging framework or static analysis.

## Rules

- Use only the JDK standard library, because demos must stay dependency-free and readable. Existing code imports only `java.*` packages.
- Stay within Java 17 language features, because the toolchain is pinned to 17 even though a newer local JDK may be on `PATH`.
- If a dependency is truly required, add it to `gradle/libs.versions.toml` and reference it as `implementation libs.<alias>` in `app/build.gradle`. Never inline Maven coordinates.
- Use `./gradlew`, never a globally installed `gradle`, so the pinned Gradle 8.10.1 is used.
- Run and document demos with `./gradlew run -PmainClass=...`, not `java -cp`, because Gradle compiles first and runs on the pinned Java 17 toolchain. The pattern READMEs use this form in their "Run the demo" section.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile, run tests, assemble |
| `./gradlew test` | Run JUnit tests (only `AppTest` exists) |
| `./gradlew run -PmainClass=<fully.qualified.DemoClass>` | Run one demo |
| `./gradlew -q run -PmainClass=<fully.qualified.DemoClass>` | Run one demo and print only its output |
| `./gradlew run` | Run `App` (Hello World) |

```sh
./gradlew -q run -PmainClass=com.frontalx.patterns.structural.decorator.EcommercePOC
```

On Windows, use `gradlew.bat`.

## Git workflow

- Develop each pattern on its own branch (`feature/<pattern>-pattern`, for example `feature/decorator-pattern`) and merge to `main` through a pull request.
- Use commit messages of the form `feat: [<pattern>] <pattern> <category> design pattern implementation.`, for example `feat: [decorator] decorator structural design pattern implementation.`
