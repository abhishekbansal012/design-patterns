package com.frontalx.patterns.structural.proxy.threadsafeproxy;

import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductCatalogService;
import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductDetails;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

// Real subject for the multi-threaded demo. Many request threads call it at the same time.
public class SlowWarehouseCatalogService implements ProductCatalogService {

    private Map<String, ProductDetails> warehouseRecords = Map.of(
            "P101", new ProductDetails("Dell XPS 13", 89990));
    // AtomicInteger, not int: count++ from several threads at once can lose updates
    private AtomicInteger apiCallCount = new AtomicInteger();

    @Override
    public ProductDetails getProductDetails(String productId) {
        apiCallCount.incrementAndGet();
        System.out.println("  [Warehouse] Fetching " + productId + " over the network (slow)...");
        simulateNetworkDelay();
        return warehouseRecords.get(productId);
    }

    public int getApiCallCount() {
        return apiCallCount.get();
    }

    // While the first request waits here, the other shoppers' requests arrive and find the cache still empty
    private void simulateNetworkDelay() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
