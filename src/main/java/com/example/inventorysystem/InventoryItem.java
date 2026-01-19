
package com.example.inventorysystem;

import javafx.beans.property.*;

public class InventoryItem {
    private final StringProperty itemName;
    private final StringProperty category;
    private final IntegerProperty quantity;
    private final StringProperty supplierName;
    private final DoubleProperty totalValue;

    public InventoryItem(String itemName, String category, int quantity, String supplierName, double totalValue) {
        this.itemName = new SimpleStringProperty(itemName);
        this.category = new SimpleStringProperty(category);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.supplierName = new SimpleStringProperty(supplierName);
        this.totalValue = new SimpleDoubleProperty(totalValue);
    }

    public StringProperty itemNameProperty() { return itemName; }
    public StringProperty categoryProperty() { return category; }
    public IntegerProperty quantityProperty() { return quantity; }
    public StringProperty supplierNameProperty() { return supplierName; }
    public DoubleProperty totalValueProperty() { return totalValue; }

    // Getters (optional if needed)
    public String getItemName() { return itemName.get(); }
    public String getCategory() { return category.get(); }
    public int getQuantity() { return quantity.get(); }
    public String getSupplierName() { return supplierName.get(); }
    public double getTotalValue() { return totalValue.get(); }
}




