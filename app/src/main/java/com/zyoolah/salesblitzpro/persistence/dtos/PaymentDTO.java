package com.zyoolah.salesblitzpro.persistence.dtos;

public class PaymentDTO {

    private String id;
    private String blitzId;
    private String blitzChannel;
    private String visitId;
    private String customerName;
    private String invoiceId;
    private String cashbookId;
    private String cashbookName;
    private String paymentMethodId;
    private String paymentMethodName;
    private String currencyId;
    private String currencyName;
    private String currencySymbol;
    private Double amount;
    private Double percentageOfInvoice;

    // Constructor with all details
    public PaymentDTO(String id, String blitzId, String blitzChannel, String visitId,
                      String customerName, String invoiceId, String cashbookId, String cashbookName,
                      String paymentMethodId, String paymentMethodName, String currencyId,
                      String currencyName, String currencySymbol, Double amount, Double percentageOfInvoice) {
        this.id = id;
        this.blitzId = blitzId;
        this.blitzChannel = blitzChannel;
        this.visitId = visitId;
        this.customerName = customerName;
        this.invoiceId = invoiceId;
        this.cashbookId = cashbookId;
        this.cashbookName = cashbookName;
        this.paymentMethodId = paymentMethodId;
        this.paymentMethodName = paymentMethodName;
        this.currencyId = currencyId;
        this.currencyName = currencyName;
        this.currencySymbol = currencySymbol;
        this.amount = amount;
        this.percentageOfInvoice = percentageOfInvoice;
    }

    // Simplified constructor
    public PaymentDTO(String id, String blitzId, String visitId, String invoiceId,
                      String cashbookId, Double amount, Double percentageOfInvoice) {
        this.id = id;
        this.blitzId = blitzId;
        this.visitId = visitId;
        this.invoiceId = invoiceId;
        this.cashbookId = cashbookId;
        this.amount = amount;
        this.percentageOfInvoice = percentageOfInvoice;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBlitzId() {
        return blitzId;
    }

    public void setBlitzId(String blitzId) {
        this.blitzId = blitzId;
    }

    public String getBlitzChannel() {
        return blitzChannel;
    }

    public void setBlitzChannel(String blitzChannel) {
        this.blitzChannel = blitzChannel;
    }

    public String getVisitId() {
        return visitId;
    }

    public void setVisitId(String visitId) {
        this.visitId = visitId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getCashbookId() {
        return cashbookId;
    }

    public void setCashbookId(String cashbookId) {
        this.cashbookId = cashbookId;
    }

    public String getCashbookName() {
        return cashbookName;
    }

    public void setCashbookName(String cashbookName) {
        this.cashbookName = cashbookName;
    }

    public String getPaymentMethodId() {
        return paymentMethodId;
    }

    public void setPaymentMethodId(String paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public void setPaymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
    }

    public String getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getPercentageOfInvoice() {
        return percentageOfInvoice;
    }

    public void setPercentageOfInvoice(Double percentageOfInvoice) {
        this.percentageOfInvoice = percentageOfInvoice;
    }
}

