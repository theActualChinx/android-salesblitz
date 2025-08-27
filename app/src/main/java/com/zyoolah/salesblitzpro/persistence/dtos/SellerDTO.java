package com.zyoolah.salesblitzpro.persistence.dtos;

public class SellerDTO {

    private String id;
    private String name;
    private String phoneNumber;
    private String customerCode;
    private double balance;
    private double creditLimit;
    private String code;

    public SellerDTO(String id, String name, String phoneNumber, String customerCode, double balance, double creditLimit, String code) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.customerCode = customerCode;
        this.balance = balance;
        this.creditLimit = creditLimit;
        this.code = code;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(double creditLimit) {
        this.creditLimit = creditLimit;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
