package com.example.inventorysystem;

public class DailyOrderSummary {
    private double avgOrders;
    private double avgReceived;
    private double completionRate;

    public DailyOrderSummary(double avgOrders, double avgReceived, double completionRate) {
        this.avgOrders = avgOrders;
        this.avgReceived = avgReceived;
        this.completionRate = completionRate;
    }

    public double getAvgOrders() { return avgOrders; }
    public double getAvgReceived() { return avgReceived; }
    public double getCompletionRate() { return completionRate; }
}
