package com.maya.jayantitraders;

public class Udhari {
    private String saleId;
    private String customerName;
    private double remainingAmount;
    private String customerMobile;

    public Udhari() {
        // Default constructor required for calls to DataSnapshot.getValue(Udhari.class)
    }

    public Udhari(String saleId, String customerName, double remainingAmount, String customerMobile) {
        this.saleId = saleId;
        this.customerName = customerName;
        this.remainingAmount = remainingAmount;
        this.customerMobile = customerMobile;
    }

    public String getSaleId() {
        return saleId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getRemainingAmount() {
        return remainingAmount;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }
}
