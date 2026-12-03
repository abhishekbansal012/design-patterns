# Abstract Factory: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Abstract Factory creates *families* of related objects that must be used together, without naming concrete classes.
- **Category:** Creational.
- **Problem it solves:** mixing incompatible objects (S3 with an Azure VM), and provider details spread across the code.
- **Roles:** Abstract factory (`CloudResourceFactory`), Concrete factories (`AWSCloudFactory`, `AzureCloudFactory`, `GCPCloudFactory`), Abstract products (`Storage`, `Compute`), Concrete products (`S3Storage`, `EC2Compute`, ...), Client (`CloudServiceClient`).
- **Key benefit:** switching providers means changing one line, the factory you pass in.
- **Guarantee:** one factory only produces products from its own family.
- **Trade-off:** adding a new *family* (Oracle Cloud) is easy. Adding a new *product type* (`Database`) means changing every factory.
- **Factory vs Abstract Factory:** one product vs a family of products.
- **Seen in:** `DocumentBuilderFactory`, UI look-and-feel toolkits, multi-cloud SDK wrappers.

## The 30-second answer

> "Abstract Factory gives you an interface for creating a family of related objects. In my repo, an app needs storage and compute, and both must come from the same cloud. `CloudResourceFactory` has `createStorage()` and `createCompute()`, and there's one implementation each for AWS, Azure and GCP. The client takes a factory in its constructor and only uses the `Storage` and `Compute` interfaces. To move from AWS to Azure, I change one line, and because each factory only returns its own provider's objects, I can't accidentally mix S3 with an Azure VM."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the `abstractfactory` folder.

"Abstract Factory sounds intimidating, but it's a factory with more than one creation method. The hard part in interviews is explaining how it differs from a regular factory. We'll use a multi-cloud example: an application that can run on AWS, Azure or Google Cloud."

### 2. The problem

"Our application needs two things: somewhere to store data, and somewhere to run code. On AWS that's S3 and EC2. On Azure it's Blob Storage and Virtual Machines. On GCP it's Cloud Storage and Compute Engine.

If the application calls `new S3Storage()` and `new EC2Compute()` directly, it's locked into AWS. Worse, nothing stops a developer from writing `new S3Storage()` in one class and `new AzureVMCompute()` in another, which mixes two clouds. These objects form a *family*, and we need to keep each family together."

### 3. The idea

**Show:** the families table from the README.

"Abstract Factory says: define one factory interface with a method for every product in the family. Each family gets its own factory class. The AWS factory only ever returns AWS objects, and the Azure factory only returns Azure objects. The client picks a factory once, and everything it creates from then on is consistent."

### 4. Code walkthrough

**Show:** `Storage.java` and `Compute.java`.

"First, the abstract products. `Storage` has a `store(data)` method, and `Compute` has `runInstance()`. The client only ever sees these two interfaces."

**Show:** `S3Storage`, `EC2Compute`, then one Azure and one GCP product.

"Next, the concrete products, one per provider per type. They just print a message, standing in for real SDK calls."

**Show:** `CloudResourceFactory.java`, then `AWSCloudFactory.java`.

"Here's the abstract factory, `CloudResourceFactory`, with `createStorage()` and `createCompute()`. `AWSCloudFactory` implements it by returning `S3Storage` and `EC2Compute`. `AzureCloudFactory` returns `BlobStorage` and `AzureVMCompute`. `GCPCloudFactory` returns the Google versions. Notice that each factory is a small, focused class whose only job is to say which classes make up its family."

**Show:** `CloudServiceClient.java`, then run it.

"Finally, the client. `CloudServiceClient` receives a `CloudResourceFactory` in its constructor, asks it for storage and compute, and keeps them as interfaces. `performOperations()` stores some data and runs an instance. It has no idea which cloud it's on.

In `main`, I pass `new AWSCloudFactory()`. When I run it, it stores data in S3 and runs an EC2 instance. If I change that one line to `new AzureCloudFactory()`, the same client now uses Blob Storage and an Azure VM. Nothing else changes. In a real app, that line would read the provider from configuration."

### 5. Factory vs Abstract Factory

"This is the question interviewers usually ask. A factory, or factory method, creates *one* kind of product, like a `Notification`. An abstract factory creates a *family* of related products, like a `Storage` *and* a `Compute` that have to match. In fact, each method in an abstract factory is a factory method, so you can think of Abstract Factory as a group of related factory methods behind one interface."

### 6. Trade-offs

"Adding a new *family* is easy. For Oracle Cloud, I'd write `OracleCloudFactory` and two product classes, and existing code doesn't change. That's the Open/Closed Principle at work.

Adding a new *product type* is expensive. If every cloud also needs a `Database`, I have to add `createDatabase()` to the interface and implement it in every factory. So the pattern fits best when the set of product types is stable and the set of families grows.

There's also more structure: in this small example, the three interfaces, three factories and six products already make twelve files."

### 7. Where you've seen it

"In Java, `DocumentBuilderFactory` returns an XML parser from whichever implementation is configured. UI toolkits use the same idea to give you buttons, checkboxes and menus that all match one theme or operating system. And any library that hides AWS, Azure or GCP behind common interfaces usually has an abstract factory inside."

### 8. Wrap-up

"To summarize: one factory interface, one implementation per family, and a client that only sees interfaces. You get consistency, because families never mix, and you can switch everything in one place. Use it when you have families of related objects, and keep the product types stable."

## Follow-up questions

**Q: What's the difference between Factory Method and Abstract Factory?**
A: Factory Method is one method that creates one product, usually overridden by subclasses. Abstract Factory is an object with several creation methods that produce a family of related products. An abstract factory is often built out of factory methods.

**Q: How would you add a new cloud provider?**
A: Create the provider's `Storage` and `Compute` implementations and a new factory that returns them. No existing class changes.

**Q: How would you add a new resource type, like a database?**
A: Add a `Database` interface and its implementations, add `createDatabase()` to `CloudResourceFactory`, and implement it in every concrete factory. Every factory changes, which is the main weakness of the pattern. A Java `default` method on the interface can soften this, but only if a sensible default exists.

**Q: How does the application choose which factory to use?**
A: Usually from configuration: a property like `cloud.provider=aws` is read at startup, and a small Simple Factory or a Spring `@Configuration` class turns it into the right `CloudResourceFactory`. The rest of the code receives the factory through dependency injection.

**Q: Should the concrete factories be singletons?**
A: They're stateless, so a single shared instance is fine and common. In Spring you'd make each one a bean and inject the one you need.

**Q: How does this help testing?**
A: In a test you can pass a fake factory that returns in-memory `Storage` and `Compute` objects, so the client can be tested without any cloud account.

## Often confused with

| Pattern | Difference |
|---|---|
| Factory / Factory Method | Creates one product, not a family. |
| Builder | Builds one complex object step by step. Abstract Factory returns several simple objects, each in one call. |
| Bridge | Separates an abstraction from its implementation so they can vary independently. Abstract Factory can be used to *create* the right implementation for a Bridge, but they solve different problems. |
