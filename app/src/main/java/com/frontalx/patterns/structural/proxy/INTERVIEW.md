# Proxy: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Proxy is a stand-in with the same interface as the real object. It controls access to the real object, and the client doesn't know it's there.
- **Category:** Structural.
- **Problem it solves:** the product page calls a slow warehouse service for the same products again and again during a flash sale. The proxy adds a cache without changing the page or the warehouse service.
- **Roles:** Subject (`ProductCatalogService`), Real subject (`WarehouseCatalogService`), Proxy (`CachingCatalogProxy`), Client (`ProductPage`).
- **How it works:** the proxy *is a* `ProductCatalogService` and *has a* `ProductCatalogService`. On a cache hit it returns the stored `ProductDetails`. On a miss it calls the real service and stores the result.
- **Demo numbers:** 5 page views of 2 products. Without the proxy, 5 warehouse calls. With the proxy, 2 calls and 3 cache hits.
- **Kinds of proxy:** caching, virtual (lazy loading), protection (access checks), remote, logging.
- **Key trait:** the client depends only on the interface. The wiring code, or a framework, decides whether it gets the proxy.
- **Packages:** `singlethreadproxy/` holds the basic proxy and its demo. `threadsafeproxy/` holds the thread-safe version and a demo that compares the two.
- **Thread safety:** `CachingCatalogProxy` has a check-then-act race. In `threadsafeproxy/`, 5 shoppers opening P101 at once cause 5 warehouse calls with the `HashMap` proxy and 1 with `ThreadSafeCachingCatalogProxy` (`ConcurrentHashMap.computeIfAbsent`).
- **Watch out for:** stale data (use a TTL or invalidation), a cache that grows forever.
- **Seen in:** Spring `@Cacheable` and `@Transactional`, Hibernate lazy loading, `java.lang.reflect.Proxy`, CDNs.
- **Don't confuse with:** Decorator (adds behavior, client stacks the layers), Adapter (changes the interface), Facade (new, simpler interface over many objects).

## The 30-second answer

> "A proxy is a stand-in for another object. It has the same interface, so the client can't tell the difference, and it decides when and how to call the real object. In my repo, the product page gets product details from a warehouse service, and every call is a slow network request. During a flash sale the same products are requested again and again. So I put a `CachingCatalogProxy` in front of the warehouse service. It implements the same `ProductCatalogService` interface, checks its cache first, and calls the warehouse only on a miss. Five page views of two products drop from five warehouse calls to two, and the product page code doesn't change at all. Spring's `@Cacheable` works the same way: Spring wraps your bean in a proxy that checks the cache before calling your method."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a picture of a shop counter during a sale.

"Picture a busy electronics shop during a sale. Customers keep asking the counter staff the price of the same laptop. The staff could walk to the back office every time. Or they could write the price on a note after the first trip and read it out to the next customer. The customers ask their question the same way either way. That counter is a proxy: it looks like the back office to the customer, but it decides when a trip to the back office is actually needed."

### 2. The problem

"Our product page shows each product's name and price. It gets them from `WarehouseCatalogService`, which calls the warehouse system over the network, and that's slow. During a flash sale, thousands of shoppers open the same handful of products, so the warehouse gets the same question thousands of times.

So where do we put a cache? If it goes inside the warehouse service, that class now has two jobs, and an admin screen that needs live prices can't get them. If it goes inside the product page, then search results, the mobile app and every other caller have to copy the same cache code. We want caching without touching either class."

### 3. The idea

"Proxy puts a stand-in between the client and the real object. The stand-in implements the same interface, so the client can't tell them apart, and it holds a reference to the real object. Every call goes through the stand-in first, and the stand-in decides what to do. It might answer from a cache, check a permission, create the real object only when needed, or forward the call over the network. In our case the decision is simple: have I seen this product ID before?"

### 4. Code walkthrough

**Show:** `ProductCatalogService.java` and `ProductDetails.java`.

"`ProductCatalogService` is the *subject*, the interface everyone depends on. It has one method, `getProductDetails(productId)`, which returns a `ProductDetails` object holding the name and price."

**Show:** `WarehouseCatalogService.java`.

"`WarehouseCatalogService` is the *real subject*. It looks up the product and prints a line to simulate a slow network call. It also counts how many times it's called, so we can measure the difference."

**Show:** `CachingCatalogProxy.java`.

"`CachingCatalogProxy` is the *proxy*. It implements the same interface and holds two things: the real service, and a `HashMap` from product ID to `ProductDetails`. In `getProductDetails`, if the map already has the ID, that's a cache hit, and it returns the stored details without touching the warehouse. Otherwise it's a miss. The proxy forwards the call to the real service, stores the result and returns it."

**Show:** `ProductPage.java`.

"`ProductPage` is the *client*. Look at its constructor: it takes a `ProductCatalogService`. It has no idea whether it's talking to the warehouse directly or to a proxy."

**Show:** `ProxyPatternDemo.java`, then run it.

"The demo replays five page views: P101, P102, P101, P101, P102. First without the proxy: five views, five warehouse calls. Then we give the same `ProductPage` class a proxy in front of a fresh warehouse service. The first view of P101 and the first view of P102 are misses, so they go to the warehouse. The other three views are cache hits. That's two warehouse calls instead of five. Scale it to ten thousand views of the same two products, and the warehouse still sees two calls."

### 5. Keeping the cache fresh

"Your interviewer's next question will be: what if the price changes? Our demo cache never expires, so the page would keep showing the old price. Real caching proxies give each entry a time to live, say five minutes, or they remove a product's entry when it's updated through the same service. And some data shouldn't be cached at all. The stock count at checkout has to be live, or you sell more laptops than you have."

### 6. Making it thread-safe

**Show:** the `if (cache.containsKey(...))` check in `CachingCatalogProxy.java`.

"There's a second problem the interviewer will look for. A web server handles many requests at once, and they all share one proxy. Our proxy checks the cache in one step and fills it in a later step. When the sale starts and five shoppers open the same laptop at the same moment, all five check the cache before any of them has filled it. All five see a miss, and all five call the warehouse. It's the same check-then-act race as the unsafe singleton."

**Show:** `ThreadSafeProxyDemo.java`, then run it.

"This demo runs five shoppers on five threads, and the warehouse takes 200 milliseconds to answer. With the `HashMap` proxy, the warehouse gets five calls. A `HashMap` can also be corrupted when two threads write to it at once."

**Show:** `ThreadSafeCachingCatalogProxy.java`.

"The fix is one line: `cache.computeIfAbsent(productId, ...)` on a `ConcurrentHashMap`. It does the check and the load as one atomic step. The first thread to miss calls the warehouse, and the other four wait and get its result. Run the demo again, and the warehouse gets exactly one call."

### 7. Other kinds of proxy

"Caching is one kind of proxy. The structure stays the same, and only the check before forwarding changes. A *virtual* proxy delays creating an expensive object, like downloading a high-resolution product image only when it's first displayed. A *protection* proxy checks the user's role before letting a refund go through. A *remote* proxy looks like a local object but forwards every call to a server, like a payment gateway client."

### 8. Where you've seen it

**Show:** a Spring service method annotated with `@Cacheable("products")`.

"In Spring, when you put `@Cacheable` on a method, Spring doesn't change your class. It wraps your bean in a proxy that checks the cache and calls your method only on a miss. That's our `CachingCatalogProxy`, generated for you. `@Transactional` and `@PreAuthorize` work the same way. This leads to a classic gotcha: if one method in the bean calls another `@Cacheable` method on `this`, the call skips the proxy, so nothing is cached."

### 9. Trade-offs

"The benefits: the real class and its callers don't change, the extra control lives in one class, and you add or remove it by changing only the wiring. The costs: one more layer to debug. For caching in particular, you also have to think about stale data, memory growth and thread safety."

### 10. Wrap-up

"To summarize: same interface, holds the real object, controls access to it, and the client doesn't know it's there. Caching is the kind you'll meet most often, through Spring's `@Cacheable`."

## Follow-up questions

**Q: Proxy or Decorator? They look identical.**
A: The structure is the same: same interface, wrapping one object. The intent differs. A decorator *adds* behavior, and the client usually builds and stacks the wrappers itself. A proxy *controls access*, there is usually only one, and the client usually doesn't know it's there because the wiring code or a framework puts it in place. A proxy may also create and manage the real object itself (a virtual proxy), which a decorator never does.

**Q: Why not put the cache inside `WarehouseCatalogService`?**
A: The class would then have two jobs, every caller would get cached data whether it wanted it or not, and you couldn't test the warehouse logic without the cache. With a proxy, an admin screen that needs live prices uses the real service directly.

**Q: How do you stop the cache from serving stale prices?**
A: Give entries a time to live, remove an entry when that product is updated, or don't cache data that changes constantly, such as stock. Which one to use is a business decision: how old can a price be before it matters?

**Q: Is the `HashMap` proxy thread-safe?**
A: No, for two reasons. First, `containsKey` followed by `put` is a check-then-act race: threads that miss at the same time all call the real service. `ThreadSafeProxyDemo` shows 5 warehouse calls for 5 simultaneous shoppers. Second, concurrent writes can corrupt a `HashMap`. `ThreadSafeCachingCatalogProxy` uses `ConcurrentHashMap.computeIfAbsent`, which is atomic, so the real service is called once per missing product even when many requests arrive together.

**Q: Why not just make `getProductDetails` `synchronized`?**
A: It would be correct, but only one request could run at a time. A shopper opening a cached phone would wait behind a shopper whose laptop is loading from the warehouse. `ConcurrentHashMap` locks only the small part of the map that holds the key, so requests for different products rarely block each other.

**Q: Any downside to calling a slow service inside `computeIfAbsent`?**
A: Yes. The loading function runs while part of the map is locked, and the Javadoc asks for it to be short and simple. A slow load can delay requests for other products stored in the same part of the map. Production caches store a `CompletableFuture` per key instead, so the lock is held only long enough to store the future. Caffeine's `AsyncLoadingCache` works this way.

**Q: The cache grows forever. What would you do in production?**
A: Limit its size and evict the least recently used entries, for example with a `LinkedHashMap` that overrides `removeEldestEntry`, or with a library such as Caffeine. When the application runs on several servers, use a shared cache such as Redis so every server sees the same data.

**Q: What is a dynamic proxy?**
A: A proxy class generated at runtime instead of written by hand. `java.lang.reflect.Proxy.newProxyInstance()` creates an object that implements the interfaces you give it and sends every call to an `InvocationHandler`. Spring uses this for beans that implement interfaces, and generates a subclass with CGLIB for beans that don't.

**Q: Why doesn't `@Cacheable` work when the method is called from the same class?**
A: The caching lives in the proxy. A call on `this` goes straight to the real object and never passes through the proxy.

**Q: Should the proxy create the real service or receive it?**
A: In this repo it receives it through the constructor, so it can wrap any `ProductCatalogService`, and you can test it with a fake. A virtual proxy is the exception: it creates the real object itself, because delaying that creation is the reason it exists.

## Often confused with

| Pattern | Interface compared with the wrapped object | Purpose |
|---|---|---|
| Proxy | Same | Control access: cache, lazy-load, check permissions, call remotely |
| Decorator | Same | Add behavior, and let the client stack layers |
| Adapter | Different | Make an incompatible interface fit |
| Facade | New and simpler, over many objects | Hide a complex subsystem |
| Flyweight | Not a wrapper | Share objects to save memory. A caching proxy stores results to save time. |
