# Adapter Pattern

**Category:** Structural | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Let a class work with code that expects a different interface, by putting a small wrapper in between that translates one interface into the other.

## Problem

The application wants to upload files through one simple method, `uploadFile(fileName, data)`. The storage services it uses already exist and have their own APIs:

- S3 expects `putObject(bucketName, key, data)`.
- FSx expects `writeFile(filePath, data)`.

You can't change those classes (they stand in for vendor SDKs), and you don't want S3- and FSx-specific calls spread through the business code.

## Solution

Write one adapter per service. Each adapter implements the interface the application expects and holds a reference to the existing service. When called, it converts the arguments and forwards the call. The S3 adapter adds the bucket name, and the FSx adapter builds a full file path.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Target | The interface the client expects | `CloudStorageService` |
| Adaptee | The existing class with an incompatible interface | `S3Storage`, `FSxStorage` |
| Adapter | Implements Target and translates calls to the Adaptee | `S3StorageAdapter`, `FSxStorageAdapter` |
| Client | Uses only the Target interface | `AWSAdapterPatternExample` |

| Adapter | Client calls | Adapter forwards to |
|---|---|---|
| `S3StorageAdapter` | `uploadFile("file1.txt", data)` | `putObject("my-s3-bucket", "file1.txt", data)` |
| `FSxStorageAdapter` | `uploadFile("file2.txt", data)` | `writeFile("/mnt/fsx/file2.txt", data)` |

## Example in this repo

Both adapters wrap their adaptee through composition: the adaptee is passed into the constructor and stored in a field. This is called an **object adapter**. The client creates each adapter and then calls `uploadFile` without knowing which storage service is behind it.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.structural.adapter.AWSAdapterPatternExample
```

Expected output:

```
Uploading file1.txt to S3 bucket: my-s3-bucket
Writing /mnt/fsx/file2.txt to FSx.
```

## Object adapter and class adapter

| | Object adapter (used here) | Class adapter |
|---|---|---|
| How | Holds the adaptee in a field | Extends the adaptee and implements the target |
| Can adapt subclasses of the adaptee | Yes | No |
| Works with `final` adaptee classes | Yes | No |
| Java support | Always | Only if the target is an interface, since Java has single inheritance |

Prefer the object adapter. It follows "composition over inheritance."

## When to use

- You want to use an existing class (legacy code, a third-party SDK) whose interface doesn't match what your code expects.
- You want several different services to look the same to the rest of the application.
- You want to isolate your code from a vendor API so it can be replaced later.

## When not to use

- You control both sides and can change the interface directly.
- The two interfaces differ so much in behavior, not just in method names and arguments, that the adapter would need its own business logic.

## Real-world examples

- `java.io.InputStreamReader` adapts a byte-based `InputStream` to a character-based `Reader`.
- `Arrays.asList(array)` lets an array be used as a `List`.
- `Collections.enumeration(collection)` adapts a `Collection` to the legacy `Enumeration` interface.
- SLF4J bindings adapt Log4j, Logback or `java.util.logging` to one logging API.
- Spring MVC's `HandlerAdapter` lets the `DispatcherServlet` call different kinds of controllers in the same way.
