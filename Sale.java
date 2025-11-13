package com.maya.jayantitraders;

import java.util.List;

public class Sale {
    private String customerName;
    private String customerMobile;
    private String customerAddress;
    private List<SalesItem> items;
    private double labourCost;
    private double transportationCharge;
    private double payment;
    private double total;
    private String date;

    public Sale() {
        // Default constructor required for calls to DataSnapshot.getValue(Sale.class)
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public void setCustomerMobile(String customerMobile) {
        this.customerMobile = customerMobile;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public List<SalesItem> getItems() {
        return items;
    }

    public void setItems(List<SalesItem> items) {
        this.items = items;
    }

    public double getLabourCost() {
        return labourCost;
    }

    public void setLabourCost(double labourCost) {
        this.labourCost = labourCost;
    }

    public double getTransportationCharge() {
        return transportationCharge;
    }

    public void setTransportationCharge(double transportationCharge) {
        this.transportationCharge = transportationCharge;
    }

    public double getPayment() {
        return payment;
    }

    public void setPayment(double payment) {
        this.payment = payment;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
