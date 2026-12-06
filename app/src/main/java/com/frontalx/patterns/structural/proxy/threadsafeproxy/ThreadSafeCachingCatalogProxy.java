package com.frontalx.patterns.structural.proxy.threadsafeproxy;

import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductCatalogService;
import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductDetails;

import java.util.concurrent.ConcurrentHashMap;

// Proxy that one instance can serve from many request threads at once.
// Compare with CachingCatalogProxy in the singlethreadproxy package, which is safe only on a single thread.
public class ThreadSafeCachingCatalogProxy implements ProductCatalogService {

    private ProductCatalogService realService;
    // Declared as ConcurrentHashMap, not Map: only ConcurrentHashMap guarantees computeIfAbsent is atomic
    private ConcurrentHashMap<String, ProductDetails> cache = new ConcurrentHashMap<>();

    public ThreadSafeCachingCatalogProxy(ProductCatalogService realService) {
        this.realService = realService;
    }

    @Override
    public ProductDetails getProductDetails(String productId) {
        // The check ("is it cached?") and the act ("load and store it") happen as one atomic step.
        // If many threads miss on the same product at once, one thread calls the real service
        // and the others wait, then get the stored result.
        return cache.computeIfAbsent(productId, id -> {
            System.out.println("  [Cache] Miss for " + id + ", forwarding to the real service");
            return realService.getProductDetails(id);
        });
    }

}
