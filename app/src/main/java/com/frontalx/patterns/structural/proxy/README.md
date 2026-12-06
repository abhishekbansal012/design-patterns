# Proxy Pattern

**Category:** Structural | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Put a stand-in object in front of a real object. The stand-in has the same interface, so the client can't tell the difference, and it controls access to the real object. In this repo, the proxy controls access by caching the real object's results.

## Problem

The product page gets each product's name and price from `WarehouseCatalogService`, which calls the warehouse system over the network. Each call is slow. During a flash sale, thousands of shoppers open the same few products, so the warehouse receives the same request again and again and slows down for everyone.

The cache has to go somewhere, and the obvious places are both bad:

- **Inside `WarehouseCatalogService`.** The class now has two jobs, talking to the warehouse and caching. Every caller gets cached data, including an admin screen that needs live prices.
- **Inside `ProductPage`.** Every other caller, such as search results or the mobile app, has to repeat the same cache code.

## Solution

Put a `CachingCatalogProxy` between the page and the warehouse service. The proxy implements the same `ProductCatalogService` interface and holds a reference to the real service. On each request it checks its cache first. It calls the real service only on a cache miss, and stores the result for next time.

Because the proxy has the same interface, neither `ProductPage` nor `WarehouseCatalogService` changes. The code that wires the objects together decides whether the page gets the real service or the proxy.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Subject | Interface shared by the real object and the proxy | `ProductCatalogService` (`getProductDetails(productId)`) |
| Real subject | Does the actual work | `WarehouseCatalogService` (simulated slow warehouse call, counts its calls) |
| Proxy | Same interface. Holds the real subject and decides when to call it. | `CachingCatalogProxy` (`HashMap` cache keyed by product ID) |
| Client | Uses the subject interface and never knows whether it has a proxy | `ProductPage` |

`ProductDetails` is the value object returned by every call (name and price). `ProxyPatternDemo` wires the objects together and replays the page views.

## Example in this repo

The package has two versions of the caching proxy:

| Package | Proxy class | What it shows |
|---|---|---|
| `singlethreadproxy/` | `CachingCatalogProxy` | The pattern itself: a `HashMap` cache in front of the warehouse. Correct only when one thread uses it. |
| `threadsafeproxy/` | `ThreadSafeCachingCatalogProxy` | The same proxy, safe to share between request threads, using `ConcurrentHashMap.computeIfAbsent`. See [Thread safety](#thread-safety). |

`threadsafeproxy/` reuses `ProductCatalogService`, `ProductDetails` and `CachingCatalogProxy` from `singlethreadproxy/`, so its demo can run both proxies against the same interface.

`ProxyPatternDemo` replays the same five page views twice: P101, P102, P101, P101, P102. Only the wiring differs between the two runs:

```java
// Run 1: the page talks to the warehouse directly
ProductPage page = new ProductPage(warehouse);

// Run 2: the same ProductPage class, with a proxy in front of a fresh warehouse service
ProductCatalogService catalog = new CachingCatalogProxy(warehouseBehindProxy);
ProductPage pageWithProxy = new ProductPage(catalog);
```

Inside the proxy, a hit returns the stored details, and a miss forwards the call and stores the result:

```java
if (cache.containsKey(productId)) {
    return cache.get(productId);                                     // hit: warehouse not called
}
ProductDetails details = realService.getProductDetails(productId);  // miss: forward the call
cache.put(productId, details);
return details;
```

Without the proxy, all 5 page views call the warehouse. With the proxy, only the first view of each product reaches the warehouse: 2 calls, and the other 3 views are served from the cache. The saving grows with traffic. If the sale brings 10,000 views of these two products, the warehouse still receives 2 calls.

## Run the demos

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.structural.proxy.singlethreadproxy.ProxyPatternDemo
./gradlew run -PmainClass=com.frontalx.patterns.structural.proxy.threadsafeproxy.ThreadSafeProxyDemo
```

Expected output of `ProxyPatternDemo`:

```
=== Without proxy: every page view calls the warehouse ===
  [Warehouse] Fetching P101 over the network (slow)...
Showing Dell XPS 13 -> ₹89990.0
  [Warehouse] Fetching P102 over the network (slow)...
Showing Sony WH-1000XM5 headphones -> ₹29990.0
  [Warehouse] Fetching P101 over the network (slow)...
Showing Dell XPS 13 -> ₹89990.0
  [Warehouse] Fetching P101 over the network (slow)...
Showing Dell XPS 13 -> ₹89990.0
  [Warehouse] Fetching P102 over the network (slow)...
Showing Sony WH-1000XM5 headphones -> ₹29990.0
Warehouse API calls: 5 for 5 page views

=== With caching proxy: repeat views are served from the cache ===
  [Cache] Miss for P101, forwarding to the real service
  [Warehouse] Fetching P101 over the network (slow)...
Showing Dell XPS 13 -> ₹89990.0
  [Cache] Miss for P102, forwarding to the real service
  [Warehouse] Fetching P102 over the network (slow)...
Showing Sony WH-1000XM5 headphones -> ₹29990.0
  [Cache] Hit for P101
Showing Dell XPS 13 -> ₹89990.0
  [Cache] Hit for P101
Showing Dell XPS 13 -> ₹89990.0
  [Cache] Hit for P102
Showing Sony WH-1000XM5 headphones -> ₹29990.0
Warehouse API calls: 2 for 5 page views
```

Expected output of `ThreadSafeProxyDemo`:

```
=== HashMap proxy: 5 shoppers open P101 the moment the sale starts ===
  [Cache] Miss for P101, forwarding to the real service
  [Cache] Miss for P101, forwarding to the real service
  [Warehouse] Fetching P101 over the network (slow)...
  [Warehouse] Fetching P101 over the network (slow)...
  [Cache] Miss for P101, forwarding to the real service
  [Cache] Miss for P101, forwarding to the real service
  [Warehouse] Fetching P101 over the network (slow)...
  [Cache] Miss for P101, forwarding to the real service
  [Warehouse] Fetching P101 over the network (slow)...
  [Warehouse] Fetching P101 over the network (slow)...
Warehouse API calls: 5 (a correct cache needs 1)

=== ConcurrentHashMap proxy: the same 5 shoppers ===
  [Cache] Miss for P101, forwarding to the real service
  [Warehouse] Fetching P101 over the network (slow)...
Warehouse API calls: 1
```

The lines in the first block appear in a different order on each run, because the five threads print at the same time. The first count depends on thread timing. It has been 5 in every test run, but it can be lower. The second count is always 1.

## Thread safety

On a web server, many request threads share one proxy instance. `CachingCatalogProxy` checks the cache and fills it in two separate steps:

```java
if (cache.containsKey(productId)) { ... }                           // step 1: check
ProductDetails details = realService.getProductDetails(productId);
cache.put(productId, details);                                      // step 2: act
```

When the sale starts, five shoppers open P101 at the same moment. `SlowWarehouseCatalogService` takes 200 ms to answer, so all five threads finish step 1 before any of them reaches step 2. All five see a miss, and all five call the warehouse. This is a check-then-act race, the same bug as [`NonSafeMultiThreadedSingleton`](../../creational/singleton/README.md#example-in-this-repo). It causes two problems:

- **Duplicate calls.** The warehouse gets 5 calls instead of 1, at the moment it is busiest. With thousands of shoppers, this burst of misses for one key is called a *cache stampede*.
- **A corrupted map.** `HashMap` isn't designed for concurrent writes. Two threads adding different products at the same time can lose an entry or damage the map's internal structure.

`ThreadSafeCachingCatalogProxy` fixes both with one call:

```java
return cache.computeIfAbsent(productId, id -> realService.getProductDetails(id));
```

`ConcurrentHashMap.computeIfAbsent` performs the check and the act as one atomic step. The first thread to miss calls the warehouse. Other threads asking for the same product wait, then receive the stored result. `ConcurrentHashMap` locks only a small part of the map at a time, so requests for other products usually don't wait.

Two details in the code matter:

- The field is declared as `ConcurrentHashMap`, not `Map`. The atomic guarantee comes from `ConcurrentHashMap`, and the `Map` interface makes no such promise. With the concrete type, nobody can later swap in a `HashMap` without the compiler stopping them.
- The call counter in `SlowWarehouseCatalogService` is an `AtomicInteger`. With a plain `int`, `count++` from several threads at once can lose updates. [`OrderCounter`](../../creational/singleton/concepts/OrderCounter.java) demonstrates this.

**Limitation.** `computeIfAbsent` runs the loading function while it holds a lock on part of the map, and its Javadoc asks for that function to be short and simple. A slow warehouse call can make requests for other products stored in the same part of the map wait. Production caches avoid this by storing a `CompletableFuture` for each product, so the lock is held only long enough to store the future. Caffeine's `AsyncLoadingCache` works this way.

## Kinds of proxy

Every proxy has the same structure. What changes is the check it makes before forwarding a call.

| Kind | What the proxy does before forwarding | E-commerce example |
|---|---|---|
| Caching (this repo) | Returns a stored result if it has one | Product details during a flash sale |
| Virtual | Creates the expensive real object only when it is first needed | A high-resolution product image downloaded only when it is first displayed |
| Protection | Checks the caller's permissions | Only support agents can issue refunds |
| Remote | Sends the call over the network to an object in another process | A local `PaymentGateway` object that calls the payment provider's API |
| Logging | Records each call | An audit log of every price change |

## Keeping the cache fresh

The demo's cache never expires. If a seller changes the price of P101, the page keeps showing the old price. A production caching proxy uses one or more of these:

- **Time to live (TTL):** each entry expires after a fixed time, such as 5 minutes for product descriptions.
- **Invalidation on write:** when a price update goes through the same service, the proxy removes that product's entry, so the next read fetches the new price.
- **Not caching volatile data:** stock counts change every second during a sale. Cache the name and description, and read stock live at checkout.

## When to use

- Calls to the real object are slow or expensive, and many requests repeat.
- You need to add caching, lazy loading, access checks, logging or remote access without changing the real class or its callers.
- Callers shouldn't need to know the extra control exists.

## When not to use

- The data must always be current, such as stock at checkout or payment status. A stale cached value causes real errors, such as overselling.
- Requests rarely repeat. The cache costs memory and code and saves nothing.
- The client should choose and stack the extra behavior itself. That is Decorator.

## Real-world examples

- Spring `@Cacheable`: Spring wraps the bean in a proxy that checks the cache before calling the method, the same job `CachingCatalogProxy` does by hand.
- Spring `@Transactional` and Spring Security `@PreAuthorize`: proxies that start a transaction or check permissions around each method call.
- Hibernate lazy loading: `EntityManager.getReference()` and lazy associations return a proxy that loads the entity from the database on first access (a virtual proxy).
- `java.lang.reflect.Proxy`: the JDK generates a proxy class at runtime for any set of interfaces. Spring AOP uses it for beans that implement interfaces.
- Java RMI and gRPC client stubs: local objects that forward each call to a remote server (remote proxies).
- CDNs such as Amazon CloudFront: a caching proxy in front of an origin server, such as an S3 bucket of product images.
