package com.frontalx.patterns.structural.proxy.singlethreadproxy;

public class ProxyPatternDemo {

    // During a flash sale, shoppers open the same few products again and again
    private static final String[] PAGE_VIEWS = {"P101", "P102", "P101", "P101", "P102"};

    public static void main(String[] args) {
        System.out.println("=== Without proxy: every page view calls the warehouse ===");
        WarehouseCatalogService warehouse = new WarehouseCatalogService();
        ProductPage page = new ProductPage(warehouse);
        showAll(page);
        System.out.println("Warehouse API calls: " + warehouse.getApiCallCount()
                + " for " + PAGE_VIEWS.length + " page views");

        System.out.println();
        System.out.println("=== With caching proxy: repeat views are served from the cache ===");
        WarehouseCatalogService warehouseBehindProxy = new WarehouseCatalogService();
        ProductCatalogService catalog = new CachingCatalogProxy(warehouseBehindProxy);
        ProductPage pageWithProxy = new ProductPage(catalog); // Same ProductPage class. It doesn't know it got a proxy.
        showAll(pageWithProxy);
        System.out.println("Warehouse API calls: " + warehouseBehindProxy.getApiCallCount()
                + " for " + PAGE_VIEWS.length + " page views");
    }

    private static void showAll(ProductPage page) {
        for (String productId : PAGE_VIEWS) {
            page.show(productId);
        }
    }

}
