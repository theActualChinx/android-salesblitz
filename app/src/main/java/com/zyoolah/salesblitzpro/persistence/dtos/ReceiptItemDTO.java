package com.zyoolah.salesblitzpro.persistence.dtos;

import java.util.Locale;

public class ReceiptItemDTO {

    private String lineId;
    private String productName;
    private String productNumber;
    private int quantity;
    private double unitPrice;
    private double lineTotal;

    public ReceiptItemDTO(String lineId, String productName, String productNumber,
                         int quantity, double unitPrice, double lineTotal) {
        this.lineId = lineId;
        this.productName = productName;
        this.productNumber = productNumber;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public String getLineId() {
        return lineId;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductNumber() {
        return productNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    // Formatted getters for display
    public String getFormattedUnitPrice() {
        return String.format(Locale.getDefault(), "$%.2f", unitPrice);
    }

    public String getFormattedLineTotal() {
        return String.format(Locale.getDefault(), "$%.2f", lineTotal);
    }

    public String getQtyPriceString() {
        return String.format(Locale.getDefault(), "%d x %s", quantity, getFormattedUnitPrice());
    }
}
