package com.zyoolah.salesblitzpro.models;

public class StockCountItem {
    private String productId;
    private String productName;
    private String productCode;
    private double systemStock;

    public StockCountItem(String productId, String productName, String productCode, double systemStock) {
        this.productId = productId;
        this.productName = productName;
        this.productCode = productCode;
        this.systemStock = systemStock;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductCode() {
        return productCode;
    }

    public double getSystemStock() {
        return systemStock;
    }
}
