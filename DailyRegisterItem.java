package com.maya.jayantitraders;

public class DailyRegisterItem {
    private String date;
    private double totalSales;
    private double totalPurchases;
    private double profit;
    private double remainingAmount;

    public DailyRegisterItem(String date, double totalSales, double totalPurchases, double profit, double remainingAmount) {
        this.date = date;
        this.totalSales = totalSales;
        this.totalPurchases = totalPurchases;
        this.profit = profit;
        this.remainingAmount = remainingAmount;
    }

    public String getDate() {
        return date;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public double getTotalPurchases() {
        return totalPurchases;
    }

    public double getProfit() {
        return profit;
    }

    public double getRemainingAmount() {
        return remainingAmount;
    }
}
