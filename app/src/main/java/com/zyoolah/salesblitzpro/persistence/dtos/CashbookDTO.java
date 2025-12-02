package com.zyoolah.salesblitzpro.persistence.dtos;

public class CashbookDTO {

    private String id;
    private String name;
    private String paymentMethodId;
    private String paymentMethodName;
    private String currencyId;
    private String currencyName;
    private String currencySymbol;

    // Constructor with all details
    public CashbookDTO(String id, String name, String paymentMethodId, String paymentMethodName,
                       String currencyId, String currencyName, String currencySymbol) {
        this.id = id;
        this.name = name;
        this.paymentMethodId = paymentMethodId;
        this.paymentMethodName = paymentMethodName;
        this.currencyId = currencyId;
        this.currencyName = currencyName;
        this.currencySymbol = currencySymbol;
    }

    // Legacy constructor for backward compatibility (IDs only)
    public CashbookDTO(String id, String name, String paymentMethod, String currency) {
        this.id = id;
        this.name = name;
        this.paymentMethodId = paymentMethod;
        this.currencyId = currency;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    // Convenience method for compatibility with Currency object interface
    public String getSymbol() {
        return currencySymbol;
    }

    // Legacy getters for backward compatibility
    @Deprecated
    public String getPaymentMethod() {
        return paymentMethodId;
    }

    @Deprecated
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethodId = paymentMethod;
    }

    @Deprecated
    public String getCurrency() {
        return currencyId;
    }

    @Deprecated
    public void setCurrency(String currency) {
        this.currencyId = currency;
    }
}
