# Adapter: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Adapter converts the interface of an existing class into the interface your code expects.
- **Category:** Structural, because it is about how classes fit together.
- **Everyday analogy:** a travel plug adapter. Your charger stays the same, and only the plug shape changes.
- **Problem it solves:** an existing or third-party API you can't change doesn't match your interface.
- **Roles:** Target (`CloudStorageService`), Adaptees (`S3Storage`, `FSxStorage`), Adapters (`S3StorageAdapter`, `FSxStorageAdapter`), Client (`AWSAdapterPatternExample`).
- **What the adapters translate:** `uploadFile(name, data)` becomes `putObject(bucket, key, data)` or `writeFile("/mnt/fsx/" + name, data)`.
- **Object adapter vs class adapter:** composition vs inheritance. Prefer composition.
- **Principles:** Open/Closed (add a new service by adding an adapter) and Single Responsibility (translation lives in one class).
- **Seen in:** `InputStreamReader`, `Arrays.asList()`, SLF4J bindings, Spring `HandlerAdapter`.
- **Don't confuse with:** Facade (simplifies a subsystem), Decorator (same interface, adds behavior).

## The 30-second answer

> "Adapter lets two incompatible interfaces work together, like a travel plug adapter. In my repo, the application wants one method, `uploadFile(fileName, data)`. But S3's API is `putObject(bucket, key, data)` and FSx's API is `writeFile(path, data)`, and I can't change those classes. So I wrote an `S3StorageAdapter` and an `FSxStorageAdapter`. Each one implements my `CloudStorageService` interface, holds the real service, and translates the call: one adds the bucket name, the other builds the file path. The business code only sees `CloudStorageService`, so supporting a new storage service means writing one more adapter."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a photo or drawing of a travel plug adapter.

"When you travel abroad, your phone charger doesn't change, and neither does the wall socket. You put a small adapter between them. The Adapter pattern does exactly that for code. Let's see it with two AWS storage services."

### 2. The problem

**Show:** `S3Storage.java` and `FSxStorage.java` side by side.

"Our application needs to upload files. We have two existing storage classes, standing in for vendor SDKs. `S3Storage` has `putObject(bucketName, key, data)`. `FSxStorage` has `writeFile(filePath, data)`. Different method names, different parameters. And these are *adaptees*: in real life they're library classes that we can't edit.

If the business code calls them directly, it ends up full of S3-specific and FSx-specific logic. Every time we add or switch a storage service, we have to edit business code."

### 3. The idea

**Show:** `CloudStorageService.java`.

"So first we decide what *we* want the API to look like. That's the *target* interface, `CloudStorageService`, with one method: `uploadFile(fileName, data)`. Our application will only ever talk to this interface. Then, for each existing service, we write an adapter that implements the target and translates calls to the real service."

### 4. Code walkthrough

**Show:** `S3StorageAdapter.java`.

"Here's the S3 adapter. It implements `CloudStorageService`. It receives an `S3Storage` in its constructor and stores it in a field. It also knows the bucket name, `my-s3-bucket`. When `uploadFile` is called, it forwards to `putObject`, adding the bucket name and passing the file name as the key. The caller never sees buckets or keys."

**Show:** `FSxStorageAdapter.java`.

"The FSx adapter follows the same shape. It wraps an `FSxStorage`, knows the mount path `/mnt/fsx/`, and in `uploadFile` it builds the full path and calls `writeFile`."

**Show:** `AWSAdapterPatternExample.java`, then run it.

"In the client, both variables are of type `CloudStorageService`. One is an S3 adapter, the other is an FSx adapter, and both are used the same way, with `uploadFile`. Running it, the first line shows the S3 call with the bucket name, and the second shows the FSx call with the full path. The client code didn't change between the two."

### 5. Object adapter and class adapter

"There are two ways to build an adapter. What we did here is an *object adapter*: the adapter *holds* the adaptee in a field. The alternative is a *class adapter*, where the adapter *extends* the adaptee and implements the target interface at the same time.

In Java, the object adapter is almost always better. A class can extend only one class, a `final` class can't be extended at all, and composition lets one adapter work with any subclass of the adaptee. That's the 'composition over inheritance' principle."

### 6. Where you've seen it

"Java's `InputStreamReader` is a textbook adapter. It takes an `InputStream`, which reads bytes, and makes it look like a `Reader`, which reads characters. `Arrays.asList` lets you use an array as a `List`. In logging, SLF4J has bindings that adapt Log4j or Logback to one common API. And in Spring MVC, `HandlerAdapter` lets the `DispatcherServlet` call annotated controllers, older controller interfaces and plain HTTP handlers in the same way."

### 7. Trade-offs

"Adapters are small and keep vendor details in one place, which makes swapping a vendor or mocking it in tests easy. The cost is one more class per adaptee and one more call in the chain. If you own both interfaces, just change one of them instead of adding an adapter."

### 8. Wrap-up

"To summarize: decide the interface your code wants, then wrap each existing class in an adapter that translates calls into it. The client stays clean, and the vendor-specific details stay inside the adapters."

## Follow-up questions

**Q: Adapter or Facade?**
A: An Adapter makes *one* existing interface match *another* interface that the client already expects. A Facade creates a *new, simpler* interface over a *whole subsystem* of classes. An adapter is about compatibility, and a facade is about simplicity.

**Q: Adapter or Decorator?**
A: Both wrap an object. An adapter *changes* the interface but keeps the behavior. A decorator *keeps* the interface and adds behavior.

**Q: Adapter or Proxy?**
A: A proxy has the *same* interface as the object it wraps, and it controls access to it (lazy loading, security, caching, remote calls). An adapter has a *different* interface from what it wraps.

**Q: Where would you configure the bucket name in real code?**
A: Not hard-coded. Pass it into the adapter's constructor from configuration, such as an environment variable or `application.yml`. That keeps the adapter reusable for any bucket.

**Q: How does this help testing?**
A: Business code depends on `CloudStorageService`, so a test can use an in-memory fake that records uploads. The adapters can be tested separately by checking that they call the adaptee with the right translated arguments.

**Q: Can an adapter do more than rename methods?**
A: Yes. It can convert data types (bytes to characters, one DTO to another), change units, or map exceptions. If it starts making business decisions, though, that logic belongs somewhere else.

## Often confused with

| Pattern | Interface compared with the wrapped object | Purpose |
|---|---|---|
| Adapter | Different | Make incompatible code work together |
| Decorator | Same | Add behavior at runtime |
| Proxy | Same | Control access (lazy loading, security, remote calls) |
| Facade | New and simpler, over many classes | Hide a complex subsystem |
| Bridge | Designed up front | Let an abstraction and its implementation vary independently |
