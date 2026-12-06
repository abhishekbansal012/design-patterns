# Structural Patterns

Structural patterns deal with **how classes and objects are combined into larger structures**. Most of them wrap or group objects so that the pieces fit together while each class stays small and focused.

| Pattern | Question it answers | Example in this repo | Docs |
|---|---|---|---|
| Adapter | How do I use an existing class whose interface doesn't match mine? | `S3StorageAdapter` and `FSxStorageAdapter` behind `CloudStorageService` | [README](adapter/README.md) · [Interview](adapter/INTERVIEW.md) |
| Composite | How do I treat a single item and a group of items the same way? | Product catalog tree of `Category` and `Product` | [README](composite/README.md) · [Interview](composite/INTERVIEW.md) |
| Decorator | How do I add features to an object at runtime without subclassing? | Discount, GST and express-delivery wrappers around an `Order` | [README](decorator/README.md) · [Interview](decorator/INTERVIEW.md) |
| Facade | How do I give clients one simple entry point to a complex subsystem? | `OrderFacade.placeOrder()` over inventory, payment, shipping and notification | [README](facade/README.md) · [Interview](facade/INTERVIEW.md) |
| Proxy | How do I control access to an object without the client noticing? | `CachingCatalogProxy` caches slow warehouse product lookups for `ProductPage` | [README](proxy/README.md) · [Interview](proxy/INTERVIEW.md) |

## How to tell them apart

Adapter, Decorator, Proxy and Composite all wrap other objects, so they are easy to mix up.

| Pattern | Wraps | Interface compared with what it wraps | Purpose |
|---|---|---|---|
| Adapter | One object | Different | Make incompatible interfaces work together |
| Decorator | One object | Same | Add behavior, and stack several layers |
| Proxy | One object | Same | Control access to it, here by caching its results |
| Composite | Many children | Same | Build trees and treat parts and wholes alike |
| Facade | Many subsystem classes | New and simpler | Hide the complexity of a subsystem |
