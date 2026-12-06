package com.frontalx.patterns.structural.proxy.singlethreadproxy;

// Client: depends only on ProductCatalogService, so it works unchanged with the real service or the proxy
public class ProductPage {

    private ProductCatalogService catalogService;

    public ProductPage(ProductCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    public void show(String productId) {
        ProductDetails details = catalogService.getProductDetails(productId);
        System.out.println("Showing " + details.getName() + " -> ₹" + details.getPrice());
    }

}
