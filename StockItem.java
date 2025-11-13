package com.maya.jayantitraders;

public class StockItem {
    private String name;
    private double quantity;
    private String size;
    private String company;
    private double price;


    public StockItem() {
        // Default constructor required for calls to DataSnapshot.getValue(StockItem.class)
    }

    public StockItem(String name, double quantity, String size, String company, double price) {
        this.name = name;
        this.quantity = quantity;
        this.size = size;
        this.company = company;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
