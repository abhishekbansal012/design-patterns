package com.frontalx.patterns.structural.proxy.singlethreadproxy;

// Subject: shared by the real service and the proxy, so a client can't tell which one it has
public interface ProductCatalogService {

    ProductDetails getProductDetails(String productId);

}
