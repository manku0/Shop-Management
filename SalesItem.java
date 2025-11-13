package com.maya.jayantitraders;

public class SalesItem {
    private String name;
    private double quantity;
    private double price;
    private String size;
    private String company;
    private String measurementType; // For Balu/Gitty: CFT or Trolly
    private Purchase purchase;

    public SalesItem() {
        // Default constructor required for calls to DataSnapshot.getValue(SalesItem.class)
    }

    public SalesItem(String name, double quantity, double price, Purchase purchase) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.purchase = purchase;
    }

    public SalesItem(String name, double quantity, double price, String size, String company, Purchase purchase) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.size = size;
        this.company = company;
        this.purchase = purchase;
    }

    public SalesItem(String name, double quantity, double price, String measurementType, Purchase purchase) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.measurementType = measurementType;
        this.purchase = purchase;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getSize() {
        return size;
    }

    public String getCompany() {
        return company;
    }

    public String getMeasurementType() {
        return measurementType;
    }

    public Purchase getPurchase() {
        return purchase;
    }
}
