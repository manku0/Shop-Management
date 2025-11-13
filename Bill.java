package com.maya.jayantitraders;

import java.util.List;

public class Bill {
    private String customerName;
    private String customerMobile;
    private String customerAddress;
    private String date;
    private List<SalesItem> items;
    private double labourCost;
    private double transportationCharge;
    private double total;
    private double payment;

    public Bill() {
        // Default constructor required for calls to DataSnapshot.getValue(Bill.class)
    }

    public Bill(String customerName, String customerMobile, String customerAddress, String date, List<SalesItem> items, double labourCost, double transportationCharge, double total, double payment) {
        this.customerName = customerName;
        this.customerMobile = customerMobile;
        this.customerAddress = customerAddress;
        this.date = date;
        this.items = items;
        this.labourCost = labourCost;
        this.transportationCharge = transportationCharge;
        this.total = total;
        this.payment = payment;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public String getDate() {
        return date;
    }

    public List<SalesItem> getItems() {
        return items;
    }

    public double getLabourCost() {
        return labourCost;
    }

    public double getTransportationCharge() {
        return transportationCharge;
    }

    public double getTotal() {
        return total;
    }

    public double getPayment() {
        return payment;
    }
}
