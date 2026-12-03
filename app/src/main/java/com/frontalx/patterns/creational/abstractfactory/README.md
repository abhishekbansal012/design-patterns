# Abstract Factory Pattern

**Category:** Creational | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Provide an interface for creating a *family* of related objects, so the client gets objects that belong together without naming their concrete classes.

## Problem

An application that runs on AWS, Azure or GCP needs both storage and compute. The two must come from the same provider: S3 with EC2, Blob Storage with Azure VMs. If the client creates each object with `new`, it is tied to one provider, and nothing stops it from mixing S3 with an Azure VM by mistake. Switching providers means editing every place that creates a resource.

## Solution

Define one factory interface with a creation method for each product in the family. Each provider gets its own factory class that returns only its own products. The client receives a factory once, and from then on it only talks to interfaces.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Abstract factory | Declares one creation method per product | `CloudResourceFactory` (`createStorage()`, `createCompute()`) |
| Concrete factories | Create the products of one family | `AWSCloudFactory`, `AzureCloudFactory`, `GCPCloudFactory` |
| Abstract products | Interfaces for each kind of product | `Storage`, `Compute` |
| Concrete products | Provider-specific implementations | `S3Storage`, `EC2Compute`, `BlobStorage`, `AzureVMCompute`, `GoogleCloudStorage`, `GoogleComputeEngine` |
| Client | Uses only the abstract factory and abstract products | `CloudServiceClient` |

The product families:

| Factory | `Storage` | `Compute` |
|---|---|---|
| `AWSCloudFactory` | `S3Storage` | `EC2Compute` |
| `AzureCloudFactory` | `BlobStorage` | `AzureVMCompute` |
| `GCPCloudFactory` | `GoogleCloudStorage` | `GoogleComputeEngine` |

## Example in this repo

`CloudServiceClient` takes a `CloudResourceFactory` in its constructor and asks it for a `Storage` and a `Compute`. `performOperations()` stores data and runs an instance without knowing which cloud it is using. The `main` method picks `AWSCloudFactory`. Changing that one line to `new AzureCloudFactory()` or `new GCPCloudFactory()` switches the whole application to another provider.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.creational.abstractfactory.CloudServiceClient
```

Expected output:

```
Storing data in AWS S3: Application Data
Running an AWS EC2 instance
```

## When to use

- The system works with several families of related products, and products from different families must not be mixed.
- You want to switch the whole family (provider, theme, platform, database vendor) in one place, often based on configuration.
- Clients should depend only on interfaces.

## When not to use

- There is only one product type. A plain factory is enough.
- New product *types* are added often. Each new type, such as a `Database` product, means changing the factory interface and every concrete factory.

## Related patterns

- Each creation method in an abstract factory is often a Factory Method.
- An application usually needs only one concrete factory, so it is often provided as a singleton or a Spring bean.

## Real-world examples

- `javax.xml.parsers.DocumentBuilderFactory` and `TransformerFactory` return parser implementations from one provider.
- UI toolkits that create matching buttons, menus and dialogs for each look-and-feel or operating system.
- Multi-cloud or multi-database libraries that return matching clients for one vendor.
