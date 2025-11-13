package com.maya.jayantitraders;

public class Customer {
    private String name;
    private String mobile;
    private String address;
    private String date;
    private double purchaseAmount;

    public Customer() {
        // Default constructor required for calls to DataSnapshot.getValue(Customer.class)
    }

    public Customer(String name, String mobile, String address, String date, double purchaseAmount) {
        this.name = name;
        this.mobile = mobile;
        this.address = address;
        this.date = date;
        this.purchaseAmount = purchaseAmount;
    }

    public String getName() {
        return name;
    }

    public String getMobile() {
        return mobile;
    }

    public String getAddress() {
        return address;
    }

    public String getDate() {
        return date;
    }

    public double getPurchaseAmount() {
        return purchaseAmount;
    }
}
