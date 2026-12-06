package com.frontalx.patterns.structural.proxy.threadsafeproxy;

import com.frontalx.patterns.structural.proxy.singlethreadproxy.CachingCatalogProxy;
import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductCatalogService;
import com.frontalx.patterns.structural.proxy.singlethreadproxy.ProductDetails;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadSafeProxyDemo {

    private static final int SHOPPERS = 5;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== HashMap proxy: " + SHOPPERS + " shoppers open P101 the moment the sale starts ===");
        SlowWarehouseCatalogService warehouse = new SlowWarehouseCatalogService();
        runFlashSale(new CachingCatalogProxy(warehouse)); // The HashMap proxy from the singlethreadproxy package
        System.out.println("Warehouse API calls: " + warehouse.getApiCallCount() + " (a correct cache needs 1)");

        System.out.println();
        System.out.println("=== ConcurrentHashMap proxy: the same " + SHOPPERS + " shoppers ===");
        SlowWarehouseCatalogService warehouseBehindSafeProxy = new SlowWarehouseCatalogService();
        runFlashSale(new ThreadSafeCachingCatalogProxy(warehouseBehindSafeProxy));
        System.out.println("Warehouse API calls: " + warehouseBehindSafeProxy.getApiCallCount());
    }

    // Runs each shopper's request on its own thread, the way a web server handles requests
    private static void runFlashSale(ProductCatalogService catalog) throws InterruptedException {
        ExecutorService requestThreads = Executors.newFixedThreadPool(SHOPPERS);
        Callable<ProductDetails> openDealPage = () -> catalog.getProductDetails("P101");
        List<Callable<ProductDetails>> requests = Collections.nCopies(SHOPPERS, openDealPage);
        requestThreads.invokeAll(requests); // Starts every request and waits until all of them finish
        requestThreads.shutdown();
    }

}
