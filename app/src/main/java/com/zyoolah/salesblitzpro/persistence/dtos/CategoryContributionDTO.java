package com.zyoolah.salesblitzpro.persistence.dtos;

public class CategoryContributionDTO {
    private String categoryName;
    private double amount;
    private int invoiceCount;
    private double percentage;

    public CategoryContributionDTO(String categoryName, double amount, int invoiceCount, double percentage) {
        this.categoryName = categoryName;
        this.amount = amount;
        this.invoiceCount = invoiceCount;
        this.percentage = percentage;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getAmount() {
        return amount;
    }

    public int getInvoiceCount() {
        return invoiceCount;
    }

    public double getPercentage() {
        return percentage;
    }
}
