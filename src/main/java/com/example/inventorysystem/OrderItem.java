package com.example.inventorysystem;
import javafx.beans.property.*;
import javafx.scene.control.Button;

public class OrderItem {
    private final IntegerProperty orderID;
    private final StringProperty itemName;
    private final IntegerProperty quantity;
    private final ObjectProperty<Button> receiveButton;

    public OrderItem(int orderID, String itemName, int quantity, Button receiveButton) {
        this.orderID = new SimpleIntegerProperty(orderID);
        this.itemName = new SimpleStringProperty(itemName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.receiveButton = new SimpleObjectProperty<>(receiveButton);
    }

    public int getOrderID() { return orderID.get(); }
    public IntegerProperty orderIDProperty() { return orderID; }

    public String getItemName() { return itemName.get(); }
    public StringProperty itemNameProperty() { return itemName; }

    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }

    public Button getReceiveButton() { return receiveButton.get(); }
    public ObjectProperty<Button> receiveButtonProperty() { return receiveButton; }
}
