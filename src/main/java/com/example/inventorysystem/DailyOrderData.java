package com.example.inventorysystem;

import java.time.LocalDate;

public class DailyOrderData {
    private LocalDate date;
    private int totalOrders;
    private int receivedOrders;

    public DailyOrderData(LocalDate date, int totalOrders, int receivedOrders) {
        this.date = date;
        this.totalOrders = totalOrders;
        this.receivedOrders = receivedOrders;
    }

    public LocalDate getDate() { return date; }
    public int getTotalOrders() { return totalOrders; }
    public int getReceivedOrders() { return receivedOrders; }
}
