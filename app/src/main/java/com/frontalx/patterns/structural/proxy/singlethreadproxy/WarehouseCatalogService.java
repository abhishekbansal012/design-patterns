package com.frontalx.patterns.structural.proxy.singlethreadproxy;

import java.util.Map;

// Real subject: does the actual work. Every call simulates a slow network call to the warehouse system.
public class WarehouseCatalogService implements ProductCatalogService {

    private Map<String, ProductDetails> warehouseRecords = Map.of(
            "P101", new ProductDetails("Dell XPS 13", 89990),
            "P102", new ProductDetails("Sony WH-1000XM5 headphones", 29990));
    private int apiCallCount;

    @Override
    public ProductDetails getProductDetails(String productId) {
        apiCallCount++;
        System.out.println("  [Warehouse] Fetching " + productId + " over the network (slow)...");
        return warehouseRecords.get(productId);
    }

    public int getApiCallCount() {
        return apiCallCount;
    }

}
