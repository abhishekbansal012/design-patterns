package com.frontalx.patterns.structural.proxy.singlethreadproxy;

import java.util.HashMap;
import java.util.Map;

// Proxy: same interface as the real service. It answers repeat requests from its cache
// and calls the real service only on a cache miss.
public class CachingCatalogProxy implements ProductCatalogService {

    private ProductCatalogService realService;
    // Safe only on a single thread. See ThreadSafeCachingCatalogProxy in the threadsafeproxy package for the version a web server needs.
    private Map<String, ProductDetails> cache = new HashMap<>();

    public CachingCatalogProxy(ProductCatalogService realService) {
        this.realService = realService;
    }

    @Override
    public ProductDetails getProductDetails(String productId) {
        if (cache.containsKey(productId)) {
            System.out.println("  [Cache] Hit for " + productId);
            return cache.get(productId);
        }
        System.out.println("  [Cache] Miss for " + productId + ", forwarding to the real service");
        ProductDetails details = realService.getProductDetails(productId);
        cache.put(productId, details);
        return details;
    }

}
