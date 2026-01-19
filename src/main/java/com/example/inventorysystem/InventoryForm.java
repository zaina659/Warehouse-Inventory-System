

package com.example.inventorysystem;

import java.time.LocalDate;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;

public class InventoryForm {

    // ------------------- Fields -------------------
    private Connection connection;
    private TableView<InventoryItem> inventoryTable = new TableView<>();
    private ObservableList<InventoryItem> inventoryData = FXCollections.observableArrayList();
    private ComboBox<String> supplierDropdown = new ComboBox<>();
    private ComboBox<String> categoryDropdown = new ComboBox<>();
    private ComboBox<String> itemDropdown = new ComboBox<>();
    private TextField tfSupplierName, tfContact, tfEmail, tfAddress;
    private TextField tfQuantity;

    // ------------------- 1. Dashboard -------------------

    public void openDashboard() {
        connection = DBConnection.getConnection();

        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.TOP_CENTER);

        Image bgImage = new Image(getClass().getResource("/com/example/inventorysystem/background.jpg").toExternalForm());
        BackgroundImage bg = new BackgroundImage(bgImage,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true));
        root.setBackground(new Background(bg));

        // 🔹 White translucent header box with title inside
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(12));
        headerBox.setStyle("""
        -fx-background-color: rgba(255,255,255,0.8);
        -fx-background-radius: 15;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 4);
    """);

        Label title = new Label("📦 Warehouse Inventory System");
        title.setFont(Font.font("Segoe UI Black", 28));
        title.setTextFill(Color.web("#0D47A1"));
        headerBox.getChildren().add(title);

        // 🔹 Buttons
        HBox buttonBox = new HBox(14);
        buttonBox.setAlignment(Pos.CENTER);
        Button btnSupplier = createStyledButton("Manage Suppliers", "#1E88E5");
        Button btnOrder = createStyledButton("Place Orders", "#1976D2");
        Button btnIncoming = createStyledButton("Incoming Shipments", "#5C6BC0");
        Button btnInventoryBtn = createStyledButton("View Inventory", "#039BE5");
        Button btnReports = createStyledButton("Reports", "#8E24AA");
        buttonBox.getChildren().addAll(btnSupplier, btnOrder, btnIncoming, btnInventoryBtn, btnReports);

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(18));
        contentBox.setStyle("""
        -fx-background-color: transparent;
        -fx-background-radius: 14;
        -fx-effect: none;
    """);
        btnSupplier.setOnAction(e -> {
            contentBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.82);
            -fx-background-radius: 14;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 6);
        """);
            contentBox.getChildren().setAll(createSupplierPane());
        });

        btnOrder.setOnAction(e -> {
            contentBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.82);
            -fx-background-radius: 14;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 6);
        """);
            contentBox.getChildren().setAll(createOrderPane());
        });

        btnIncoming.setOnAction(e -> {
            contentBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.82);
            -fx-background-radius: 14;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 6);
        """);
            contentBox.getChildren().setAll(createShipmentPane());
        });

        btnInventoryBtn.setOnAction(e -> {
            contentBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.82);
            -fx-background-radius: 14;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 6);
        """);
            contentBox.getChildren().setAll(createInventoryPane());
            loadInventory();
        });

        btnReports.setOnAction(e -> {
            contentBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.82);
            -fx-background-radius: 14;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 6);
        """);
            showReportsWindow();
        });



    /*    btnSupplier.setOnAction(e -> contentBox.getChildren().setAll(createSupplierPane()));
        btnOrder.setOnAction(e -> contentBox.getChildren().setAll(createOrderPane()));
        btnIncoming.setOnAction(e -> contentBox.getChildren().setAll(createShipmentPane()));
        btnInventoryBtn.setOnAction(e -> {
            contentBox.getChildren().setAll(createInventoryPane());
            loadInventory();
        });*/
        btnReports.setOnAction(e -> showReportsWindow());

        root.getChildren().addAll(headerBox, buttonBox, contentBox);

        Scene scene = new Scene(root, 900, 650);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Warehouse Inventory System — Dashboard");
        stage.show();

        loadSuppliers();
        loadCategories();
    }


    // ------------------- 2. Supplier Pane -------------------
    // ------------------- 2. Supplier Pane -------------------
    private VBox createSupplierPane() {
        VBox vbox = new VBox(14);
        vbox.setPadding(new Insets(22));
        vbox.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #F7FAFF, #F9F0FB);
        -fx-background-radius: 12;
    """);

        Label header = new Label("👷 Manage Suppliers");
        header.setFont(Font.font("Segoe UI Semibold", 20));
        header.setTextFill(Color.web("#0D47A1"));

        tfSupplierName = createStyledField("Supplier Name");
        tfContact = createStyledField("Contact Number");
        tfEmail = createStyledField("Email");
        tfAddress = createStyledField("Address");

        // Buttons
        HBox buttons = new HBox(12);
        Button btnAddSupplier = createStyledButton("Add Supplier", "#1E88E5");
        btnAddSupplier.setOnAction(e -> addSupplier());

        Button btnRefresh = createStyledButton("Refresh List", "#8E24AA");
        btnRefresh.setOnAction(e -> loadSuppliers());

        Button btnViewSuppliers = createStyledButton("View Suppliers", "#3949AB"); // 💙 new button
        btnViewSuppliers.setOnAction(e -> showSuppliersTable()); // function below

        buttons.getChildren().addAll(btnAddSupplier, btnRefresh, btnViewSuppliers);

        supplierDropdown.setPromptText("Select Supplier");
        supplierDropdown.setStyle("""
        -fx-background-radius: 8;
        -fx-border-color:#BBDEFB;
        -fx-font-size:14px;
        -fx-padding:6;
    """);

        vbox.getChildren().addAll(header,
                new Label("Existing Suppliers:"), supplierDropdown, new Separator(),
                new Label("Add New Supplier:"), tfSupplierName, tfContact, tfEmail, tfAddress, buttons);

        return vbox;
    }
    // 💡 Function to show all suppliers in a TableView
    private void showSuppliersTable() {
        Stage stage = new Stage();
        stage.setTitle("📋 Supplier List");

        TableView<Supplier> table = new TableView<>();

        TableColumn<Supplier, String> nameCol = new TableColumn<>("Supplier Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Supplier, String> contactCol = new TableColumn<>("Contact");
        contactCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getContact()));

        TableColumn<Supplier, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

        TableColumn<Supplier, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));

        table.getColumns().addAll(nameCol, contactCol, emailCol, addressCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("""
        -fx-font-size: 14px;
        -fx-background-color: white;
        -fx-selection-bar: #64B5F6;
        -fx-selection-bar-non-focused: #BBDEFB;
    """);

        // Fetch data from DB
        ObservableList<Supplier> suppliers = FXCollections.observableArrayList();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Suppliers");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                suppliers.add(new Supplier(
                        rs.getString("SupplierName"),
                        rs.getString("ContactNumber"),
                        rs.getString("Email"),
                        rs.getString("Address")
                ));

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        table.setItems(suppliers);

        VBox layout = new VBox(15, new Label("📦 Registered Suppliers:"), table);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #E3F2FD, #F3E5F5);
        -fx-background-radius: 12;
    """);

        Scene scene = new Scene(layout, 700, 400);
        stage.setScene(scene);
        stage.show();
    }

    private TextField createStyledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMinWidth(140);
        tf.setPrefWidth(180);
        tf.setMaxWidth(220);
        tf.setStyle("""
            -fx-background-color: #FFFFFF;
            -fx-border-color: #D1E9FF;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 6;
            -fx-font-size: 13px;
            -fx-effect: dropshadow(gaussian, rgba(160,180,240,0.06), 6, 0, 0, 2);
        """);
        return tf;
    }

    private void addSupplier() {
        try {
            String sql = "INSERT INTO Suppliers (SupplierName, ContactNumber, Email, Address) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, tfSupplierName.getText());
            ps.setString(2, tfContact.getText());
            ps.setString(3, tfEmail.getText());
            ps.setString(4, tfAddress.getText());
            ps.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Supplier Added Successfully!");
            tfSupplierName.clear();
            tfContact.clear();
            tfEmail.clear();
            tfAddress.clear();
            loadSuppliers();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    private void loadSuppliers() {
        supplierDropdown.getItems().clear();
        try {
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();
            String sql = "SELECT SupplierName FROM Suppliers";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                supplierDropdown.getItems().add(rs.getString("SupplierName"));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // ------------------- 3. Order Pane -------------------
    private VBox createOrderPane() {
        VBox vbox = new VBox(14);
        vbox.setPadding(new Insets(22));
        vbox.setStyle("""
            -fx-background-color: linear-gradient(to bottom right, #EAF6FF, #FFF2F8);
            -fx-background-radius: 12;
        """);

        Label header = new Label("📑 Place New Order");
        header.setFont(Font.font("Segoe UI Semibold", 20));
        header.setTextFill(Color.web("#0D47A1"));

        categoryDropdown.setPromptText("Select Category");
        itemDropdown.setPromptText("Select Item");
        tfQuantity = createStyledField("Quantity");

        categoryDropdown.setStyle("""
            -fx-background-radius: 8;
            -fx-border-color:#BBDEFB;
            -fx-font-size:14px;
            -fx-padding:6;
        """);
        itemDropdown.setStyle("""
            -fx-background-radius: 8;
            -fx-border-color:#E1BEE7;
            -fx-font-size:14px;
            -fx-padding:6;
        """);

        categoryDropdown.setOnAction(e -> loadItemsByCategory(categoryDropdown.getValue()));

        Button btnPlaceOrder = createStyledButton("Place Order", "#039BE5");
        btnPlaceOrder.setOnAction(e -> placeOrder());

        vbox.getChildren().addAll(header,
                new Label("Supplier:"), supplierDropdown,
                new Label("Category:"), categoryDropdown,
                new Label("Item Name:"), itemDropdown,
                tfQuantity, btnPlaceOrder);

        return vbox;
    }

    private void loadCategories() {
        categoryDropdown.getItems().clear();
        categoryDropdown.getItems().addAll("Electrical", "Construction", "Machinery", "Other");
    }

    private void loadItemsByCategory(String category) {
        itemDropdown.getItems().clear();
        if (category == null) return;
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT ItemName FROM ItemPrices WHERE Category = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                itemDropdown.getItems().add(rs.getString("ItemName"));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error loading items: " + e.getMessage());
        }
    }

    private void placeOrder() {
        try {
            if (supplierDropdown.getValue() == null || categoryDropdown.getValue() == null
                    || itemDropdown.getValue() == null || tfQuantity.getText().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Please select supplier, category, item and enter quantity.");
                return;
            }
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();

            String sql = "INSERT INTO Orders (SupplierID, Category, ItemName, QuantityOrdered, Status) " +
                    "VALUES ((SELECT SupplierID FROM Suppliers WHERE SupplierName=?), ?, ?, ?, 'Pending')";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, supplierDropdown.getValue());
            ps.setString(2, categoryDropdown.getValue());
            ps.setString(3, itemDropdown.getValue());
            ps.setInt(4, Integer.parseInt(tfQuantity.getText()));
            ps.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Order Placed Successfully!");
            itemDropdown.getSelectionModel().clearSelection();
            tfQuantity.clear();
        } catch (NumberFormatException nfe) {
            showAlert(Alert.AlertType.ERROR, "Quantity must be a number.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // ------------------- 4. Incoming Shipments -------------------

    private VBox createShipmentPane() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #F8FBFF, #F7F1FA);
        -fx-background-radius: 12;
    """);

        Label title = new Label("📦 Pending Orders for Incoming Shipments");
        title.setFont(Font.font("Segoe UI Semibold", 18));
        title.setTextFill(Color.web("#0D47A1"));

        TableView<OrderItem> pendingTable = new TableView<>();
        ObservableList<OrderItem> pendingData = FXCollections.observableArrayList();

        TableColumn<OrderItem, Integer> colOrderID = new TableColumn<>("Order ID");
        colOrderID.setCellValueFactory(cellData -> cellData.getValue().orderIDProperty().asObject());

        TableColumn<OrderItem, String> colItemName = new TableColumn<>("Item Name");
        colItemName.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());

        TableColumn<OrderItem, Integer> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());

        TableColumn<OrderItem, Button> colAction = new TableColumn<>("Action");
        colAction.setCellValueFactory(cellData -> cellData.getValue().receiveButtonProperty());

        pendingTable.getColumns().addAll(colOrderID, colItemName, colQty, colAction);
        pendingTable.setItems(pendingData);
        pendingTable.setPrefHeight(380);
        pendingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        pendingTable.setStyle("""
        -fx-font-size: 13px;
        -fx-selection-bar: #BBDEFB;
        -fx-background-radius:10;
    """);

        loadPendingOrders(pendingData);
        vbox.getChildren().addAll(title, pendingTable);

        return vbox;
    }

    private void loadPendingOrders(ObservableList<OrderItem> pendingData) {
        pendingData.clear();
        try {
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();
            String sql = "SELECT * FROM Orders WHERE Status='Pending'";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                int orderId = rs.getInt("OrderID");
                String itemName = rs.getString("ItemName");
                int qty = rs.getInt("QuantityOrdered");
                int supplierID = rs.getInt("SupplierID");
                String category = rs.getString("Category");

                Button receiveBtn = createStyledSmallButton("Mark as Received", "#5C6BC0");
                receiveBtn.setOnAction(e -> receiveSingleOrder(orderId, itemName, qty, category, supplierID, pendingData));

                pendingData.add(new OrderItem(orderId, itemName, qty, receiveBtn));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    private Button createStyledSmallButton(String text, String color) {
        Button btn = new Button(text);
        String base = "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8; -fx-padding: 6 10 6 10;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", -15%); -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8; -fx-padding: 6 10 6 10;"));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void receiveSingleOrder(int orderId, String itemName, int qty, String category, int supplierID, ObservableList<OrderItem> pendingData) {
        try {
            if (connection == null || connection.isClosed())
                connection = DBConnection.getConnection();

            // ✅ 1. Price fetch (optional)
            double price = 0;
            PreparedStatement psPrice = connection.prepareStatement(
                    "SELECT Price FROM ItemPrices WHERE ItemName=?"
            );
            psPrice.setString(1, itemName);
            ResultSet rsPrice = psPrice.executeQuery();
            if (rsPrice.next()) price = rsPrice.getDouble("Price");

            // ✅ 2. Add to Inventory
            String sqlInv = "INSERT INTO InventoryItems (ItemName, Category, Quantity, SupplierID, Price, Location) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psInv = connection.prepareStatement(sqlInv);
            psInv.setString(1, itemName);
            psInv.setString(2, category);
            psInv.setInt(3, qty);
            psInv.setInt(4, supplierID);
            psInv.setDouble(5, price);
            psInv.setString(6, "Warehouse");
            psInv.executeUpdate();

            // ✅ 3. Update Order Status
            String sqlUpdate = "UPDATE Orders SET Status='Received' WHERE OrderID=?";
            PreparedStatement psUpdate = connection.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, orderId);
            psUpdate.executeUpdate();

            // ✅ 4. Record in IncomingShipments
            String sqlShip = "INSERT INTO IncomingShipments (OrderID, ItemName, QuantityReceived  , ReceivedDate) VALUES (?, ?, ?, GETDATE())";
            PreparedStatement psShip = connection.prepareStatement(sqlShip);
            psShip.setInt(1, orderId);
            psShip.setString(2, itemName);
            psShip.setInt(3, qty);
            psShip.executeUpdate();

            // ✅ 5. Remove from table
            pendingData.removeIf(o -> o.getOrderID() == orderId);

            // ✅ 6. Confirmation alert
            showAlert(Alert.AlertType.INFORMATION, "Order ID " + orderId + " received and added to inventory!");

            // ✅ 7. Refresh inventory list
            loadInventory();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    //} ------------------- 5. Inventory Pane -------------------
    private VBox createInventoryPane() {
        VBox vbox = new VBox(14);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("""
            -fx-background-color: linear-gradient(to bottom right, #FFFFFF, #F4F7FB);
            -fx-background-radius: 12;
        """);

        Label header = new Label("📚 View Inventory");
        header.setFont(Font.font("Segoe UI Semibold", 20));
        header.setTextFill(Color.web("#0D47A1"));
        header.setAlignment(Pos.CENTER);

        TableColumn<InventoryItem, String> colName = new TableColumn<>("Item Name");
        colName.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());

        TableColumn<InventoryItem, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(cellData -> cellData.getValue().categoryProperty());

        TableColumn<InventoryItem, Integer> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());

        TableColumn<InventoryItem, String> colSupplier = new TableColumn<>("Supplier");
        colSupplier.setCellValueFactory(cellData -> cellData.getValue().supplierNameProperty());

        TableColumn<InventoryItem, Double> colTotalValue = new TableColumn<>("Total Value (Rs)");
        colTotalValue.setCellValueFactory(cellData -> cellData.getValue().totalValueProperty().asObject());

        inventoryTable.getColumns().setAll(colName, colCategory, colQty, colSupplier, colTotalValue);
        inventoryTable.setItems(inventoryData);
        inventoryTable.setPrefHeight(420);
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        inventoryTable.setStyle("""
            -fx-font-size: 13px;
            -fx-selection-bar: #C5E1FF;
            -fx-background-radius: 10;
            -fx-border-radius: 10;
        """);

        // Styled header
        for (TableColumn<?, ?> c : inventoryTable.getColumns()) {
            String headerText = c.getText();
            c.setText("");
            Label lbl = new Label(headerText);
            lbl.setFont(Font.font("Segoe UI Semibold", 13));
            lbl.setTextFill(Color.web("#1565C0"));
            c.setGraphic(lbl);
        }

        vbox.getChildren().addAll(header, inventoryTable);
        return vbox;
    }

    private void loadInventory() {
        inventoryData.clear();
        try {
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();

            String sql = "SELECT i.ItemName, i.Category, i.Quantity, i.Price, s.SupplierName " +
                    "FROM InventoryItems i LEFT JOIN Suppliers s ON i.SupplierID=s.SupplierID";

            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                double price = rs.getDouble("Price");
                int qty = rs.getInt("Quantity");
                double totalValue = price * qty;

                inventoryData.add(new InventoryItem(
                        rs.getString("ItemName"),
                        rs.getString("Category"),
                        qty,
                        rs.getString("SupplierName"),
                        totalValue
                ));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    // ------------------- 6. Reports Window -------------------
    private void showReportsWindow() {
        Stage reportStage = new Stage();
        reportStage.setTitle("📊 Reports Dashboard");

        VBox reportRoot = new VBox(25);
        reportRoot.setAlignment(Pos.CENTER);
        reportRoot.setPadding(new Insets(30));
        reportRoot.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, rgba(255,255,255,0.92), rgba(240,240,255,0.9));
        -fx-background-radius: 20;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 5);
    """);

        Label heading = new Label("📈 Reports Overview");
        heading.setFont(Font.font("Segoe UI Black", 28));
        heading.setTextFill(Color.web("#1A237E"));

        double btnWidth = 260;
        double btnHeight = 60;
        String commonStyle = """
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-text-fill: white;
        -fx-background-radius: 12;
        -fx-cursor: hand;
    """;

        Button btnPieChart = new Button("📊 View Category-wise Pie Chart");
        btnPieChart.setPrefSize(btnWidth, btnHeight);
        btnPieChart.setStyle(commonStyle + "-fx-background-color: linear-gradient(to right, #1976D2, #64B5F6);");
        btnPieChart.setOnAction(e -> showCategoryPieChart());

        Button btnSummary = new Button("📋 View Summary Report");
        btnSummary.setPrefSize(btnWidth, btnHeight);
        btnSummary.setStyle(commonStyle + "-fx-background-color: linear-gradient(to right, #2E7D32, #66BB6A);");
        btnSummary.setOnAction(e -> openSummaryReport());

        Button btnLowStock = new Button("⚠️ Low Stock Report");
        btnLowStock.setPrefSize(btnWidth, btnHeight);
        btnLowStock.setStyle(commonStyle + "-fx-background-color: linear-gradient(to right, #F48FB1, #F06292);");
        btnLowStock.setOnAction(e -> showLowStock());

        Button btnTop5 = new Button("⭐ Top 5 Items by Quantity");
        btnTop5.setPrefSize(btnWidth, btnHeight);
        btnTop5.setStyle(commonStyle + "-fx-background-color: linear-gradient(to right, #5C6BC0, #7E57C2);");
        btnTop5.setOnAction(e -> showTopStockedItems());

        // NEW button for Daily Orders Report
        Button btnDailyOrders = new Button("📆 Daily Orders Report");
        btnDailyOrders.setPrefSize(btnWidth, btnHeight);
        btnDailyOrders.setStyle(commonStyle + "-fx-background-color: linear-gradient(to right, #0288D1, #4FC3F7);");
        btnDailyOrders.setOnAction(e -> openDailyOrdersReportWindow());

        reportRoot.getChildren().addAll(
                heading,
                btnPieChart,
                btnSummary,
                btnLowStock,
                btnTop5,
                btnDailyOrders
        );

        Scene scene = new Scene(reportRoot, 500, 560);
        reportStage.setScene(scene);
        reportStage.show();
    }
    private void openDailyOrdersReportWindow() {
        Stage dailyStage = new Stage();
        dailyStage.setTitle("📆 Daily Orders Report");

        VBox pane = showDailyOrdersReportWindow(); // reuse your existing layout builder

        Scene scene = new Scene(pane, 650, 520);
        dailyStage.setScene(scene);
        dailyStage.show();
    }

    /**
     * Fetch daily orders and received counts between two dates (inclusive).
     * Returns a list of tuple-like objects (dateString, totalOrders, receivedOrders).
     */

    private VBox showDailyOrdersReportWindow() {
        VBox pane = new VBox(20);
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setPadding(new Insets(25));
        pane.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #E3F2FD, #EDE7F6);
        -fx-background-radius: 16;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 5);
    """);

        Label title = new Label("📊 Daily Order Report");
        title.setFont(Font.font("Segoe UI Black", 26));
        title.setTextFill(Color.web("#3F51B5"));

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Select a date");
        datePicker.setStyle("""
        -fx-font-size: 16px;
        -fx-background-radius: 10;
        -fx-border-color: #5C6BC0;
        -fx-border-radius: 10;
        -fx-padding: 6 10;
    """);

        Button btnShow = new Button("Show Report");
        btnShow.setStyle("""
        -fx-background-color: linear-gradient(to right, #3949AB, #5C6BC0);
        -fx-text-fill: white;
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-background-radius: 10;
        -fx-padding: 8 25;
        -fx-cursor: hand;
    """);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Order Type");
        xAxis.setTickLabelFont(Font.font("Segoe UI", 14));

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setTickLabelFont(Font.font("Segoe UI", 14));

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Orders Placed vs Orders Received");
        chart.setPrefHeight(350);
        chart.setLegendVisible(false);
        chart.setStyle("-fx-font-size: 14px; -fx-bar-fill: #5C6BC0;");

        // ✅ New Labels under chart to show numeric counts
        Label lblTotal = new Label();
        Label lblReceived = new Label();

        lblTotal.setFont(Font.font("Segoe UI Semibold", 16));
        lblReceived.setFont(Font.font("Segoe UI Semibold", 16));
        lblTotal.setTextFill(Color.web("#1E88E5"));
        lblReceived.setTextFill(Color.web("#7B1FA2"));

        HBox summaryBox = new HBox(40, lblTotal, lblReceived);
        summaryBox.setAlignment(Pos.CENTER);

        btnShow.setOnAction(e -> {
            if (datePicker.getValue() == null) {
                showAlert(Alert.AlertType.WARNING, "Please select a date first.");
                return;
            }

            chart.getData().clear();
            DailyOrderData data = fetchDailyOrderDataForDate(datePicker.getValue());

            if (data != null) {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.getData().add(new XYChart.Data<>("Orders Placed", data.getTotalOrders()));
                series.getData().add(new XYChart.Data<>("Orders Received", data.getReceivedOrders()));
                chart.getData().add(series);

                // Show numeric summary below chart
                lblTotal.setText("🛒 Total Orders Placed: " + data.getTotalOrders());
                lblReceived.setText("📦 Orders Received: " + data.getReceivedOrders());
            } else {
                lblTotal.setText("");
                lblReceived.setText("");
            }
        });

        pane.getChildren().addAll(title, datePicker, btnShow, chart, summaryBox);
        return pane;
    }


    private DailyOrderData fetchDailyOrderDataForDate(LocalDate date) {
        DailyOrderData data = null;

        // ✅ Use only Orders table to get accurate counts
        String sql = """
        SELECT 
            COUNT(OrderID) AS TotalOrders,
            SUM(CASE WHEN Status = 'Received' THEN 1 ELSE 0 END) AS ReceivedOrders
        FROM Orders
        WHERE CAST(OrderDate AS DATE) = ?
    """;

        try {
            if (connection == null || connection.isClosed()) {
                connection = DBConnection.getConnection();
            }

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("TotalOrders");
                int received = rs.getInt("ReceivedOrders");

                // Agar dono 0 hain, matlab us din koi order place nahi hua
                if (total == 0 && received == 0) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "📅 No orders found for this date: " + date);
                    return null;
                }

                data = new DailyOrderData(date, total, received);
            }

        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "⚠ SQL Error: " + ex.getMessage());
        }

        return data;
    }


    private void showLowStock() {
        Stage stage = new Stage();
        stage.setTitle("⚠️ Low Stock Items");

        TableView<InventoryItem> table = new TableView<>();
        ObservableList<InventoryItem> lowStockData = FXCollections.observableArrayList();

        TableColumn<InventoryItem, String> colName = new TableColumn<>("Item Name");
        colName.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        TableColumn<InventoryItem, Integer> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());

        table.getColumns().addAll(colName, colQty);
        table.setItems(lowStockData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);
        table.setStyle("-fx-font-size:13px; -fx-selection-bar: #FFCDD2;");

        try {
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();
            String sql = "SELECT ItemName, Quantity FROM InventoryItems WHERE Quantity < 10";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                lowStockData.add(new InventoryItem(
                        rs.getString("ItemName"),
                        "", // Category not needed
                        rs.getInt("Quantity"),
                        "", // Supplier not needed
                        0   // TotalValue not needed
                ));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }

        Button closeBtn = createStyledButton("Close", "#37474F");
        closeBtn.setOnAction(e -> stage.close());

        VBox layout = new VBox(18, table, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(18));
        layout.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #FFF7F9, #FFFDE7);
        -fx-background-radius: 12;
    """);

        Scene scene = new Scene(layout, 620, 520);
        stage.setScene(scene);
        stage.show();
    }

    private void showCategoryPieChart() {
        Stage stage = new Stage();
        stage.setTitle("📊 Inventory Category Distribution");

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        try {
            if (connection == null || connection.isClosed()) connection = DBConnection.getConnection();
            String sql = "SELECT Category, SUM(Quantity) AS TotalItems FROM InventoryItems GROUP BY Category";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String category = rs.getString("Category");
                int total = rs.getInt("TotalItems");
                data.add(new PieChart.Data(category == null ? "Uncategorized" : category, total));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error loading chart data: " + e.getMessage());
            return;
        }

        if (data.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No inventory data available to build pie chart.");
            return;
        }

        PieChart pieChart = new PieChart(data);
        pieChart.setTitle("Category-wise Stock Distribution");
        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(true);
        pieChart.setClockwise(true);
        pieChart.setStartAngle(90);
        pieChart.setPrefSize(380, 380);
        pieChart.setStyle("-fx-font-size: 14px; -fx-background-color: transparent;");

        String[] brightColors = {"#5B9DFF", "#A67CFF", "#FF80C0"};
        int totalCount = data.stream().mapToInt(d -> (int) d.getPieValue()).sum();

        Platform.runLater(() -> {
            for (int i = 0; i < data.size(); i++) {
                PieChart.Data d = data.get(i);
                String color = brightColors[i % brightColors.length];
                Node sliceNode = d.getNode();
                if (sliceNode != null) sliceNode.setStyle("-fx-pie-color: " + color + ";");

                int idx = 0;
                for (Node legendItem : pieChart.lookupAll(".chart-legend-item")) {
                    if (idx == i) {
                        Node symbol = legendItem.lookup(".chart-legend-item-symbol");
                        if (symbol != null) symbol.setStyle("-fx-background-color: " + color + ";");
                        break;
                    }
                    idx++;
                }
            }
        });

        VBox textInfo = new VBox(12);
        textInfo.setAlignment(Pos.CENTER_LEFT);
        textInfo.setPadding(new Insets(8));

        Label summaryHeader = new Label("📊 Category Summary");
        summaryHeader.setFont(Font.font("Segoe UI Semibold", 18));
        summaryHeader.setTextFill(Color.web("#2C387E"));
        textInfo.getChildren().add(summaryHeader);

        for (int i = 0; i < data.size(); i++) {
            PieChart.Data d = data.get(i);
            double percent = totalCount == 0 ? 0.0 : ((d.getPieValue() / totalCount) * 100.0);
            Label lbl = new Label(String.format("• %s — %d items (%.1f%%)", d.getName(), (int) d.getPieValue(), percent));
            lbl.setFont(Font.font("Segoe UI Bold", 15));
            lbl.setTextFill(Color.web(brightColors[i % brightColors.length]));
            textInfo.getChildren().add(lbl);
        }

        Label totalLbl = new Label("Total Items Across All Categories: " + totalCount);
        totalLbl.setFont(Font.font("Segoe UI Semibold", 15));
        totalLbl.setTextFill(Color.web("#1A237E"));
        textInfo.getChildren().add(totalLbl);

        HBox mainBox = new HBox(35, pieChart, textInfo);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setPadding(new Insets(20));

        Button closeBtn = createStyledButton("Close", "#3949AB");
        closeBtn.setOnAction(e -> stage.close());

        Label heading = new Label("Warehouse Inventory Category Report");
        heading.setFont(Font.font("Segoe UI Semibold", 18));
        heading.setTextFill(Color.web("#0D47A1"));

        VBox layout = new VBox(20, heading, mainBox, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #E3F2FD, #F8EAF6);
        -fx-background-radius: 12;
    """);

        Scene scene = new Scene(layout, 750, 550);
        stage.setScene(scene);
        stage.show();
    }

    private void openSummaryReport() {
        Stage reportStage = new Stage();
        reportStage.setTitle("📈 Inventory Summary Report");
        reportStage.initModality(Modality.APPLICATION_MODAL);

        Label title = new Label("📊 Inventory Summary Report");
        title.setFont(Font.font("Segoe UI Black", 28));
        title.setTextFill(Color.web("#0D47A1"));

        int totalItems = 0, totalQty = 0;
        double totalValue = 0;

        try (Connection conn = DBConnection.getConnection()) {
            ResultSet r1 = conn.createStatement().executeQuery("SELECT COUNT(*) AS totalItems FROM InventoryItems");
            if (r1.next()) totalItems = r1.getInt("totalItems");

            ResultSet r2 = conn.createStatement().executeQuery("SELECT SUM(Quantity) AS totalQty FROM InventoryItems");
            if (r2.next()) totalQty = r2.getInt("totalQty");

            ResultSet r3 = conn.createStatement().executeQuery("SELECT SUM(Quantity * Price) AS totalValue FROM InventoryItems");
            if (r3.next()) totalValue = r3.getDouble("totalValue");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }

        Label itemLabel = new Label("📦 Total Items: " + totalItems);
        itemLabel.setFont(Font.font("Segoe UI Semibold", 18));
        itemLabel.setTextFill(Color.web("#1B5E20"));

        Label qtyLabel = new Label("📊 Total Quantity: " + totalQty);
        qtyLabel.setFont(Font.font("Segoe UI Semibold", 18));
        qtyLabel.setTextFill(Color.web("#0277BD"));

        Label valueLabel = new Label("💰 Total Stock Value: Rs " + String.format("%.2f", totalValue));
        valueLabel.setFont(Font.font("Segoe UI Bold", 20));
        valueLabel.setTextFill(Color.web("#D32F2F"));

        VBox reportBox = new VBox(10, itemLabel, qtyLabel, valueLabel);
        reportBox.setAlignment(Pos.CENTER);
        reportBox.setPadding(new Insets(16));
        reportBox.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 12;
        -fx-border-color: #E3F2FD;
        -fx-border-radius: 12;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 4);
    """);

        Button closeButton = createStyledButton("Close", "#37474F");
        closeButton.setOnAction(e -> reportStage.close());

        VBox layout = new VBox(18, title, reportBox, closeButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #F3F7FF, #FFF4F8);");

        Scene scene = new Scene(layout, 750, 520);
        reportStage.setScene(scene);
        reportStage.show();
    }

    private void showTopStockedItems() {
        Stage stage = new Stage();
        stage.setTitle("Top 5 Most Stocked Items");

        TableView<InventoryItem> table = new TableView<>();
        ObservableList<InventoryItem> data = FXCollections.observableArrayList();

        TableColumn<InventoryItem, String> colName = new TableColumn<>("Item");
        colName.setCellValueFactory(cell -> cell.getValue().itemNameProperty());

        TableColumn<InventoryItem, Integer> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(cell -> cell.getValue().quantityProperty().asObject());

        table.getColumns().addAll(colName, colQty);
        table.setItems(data);
        table.setPrefHeight(350);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-size:13px; -fx-selection-bar: #C5E1FF;");

        // 🔹 Fetch Top 5 Items
        try {
            if (connection == null || connection.isClosed())
                connection = DBConnection.getConnection();

            String sql = "SELECT TOP 5 ItemName, Quantity FROM InventoryItems ORDER BY Quantity DESC";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                data.add(new InventoryItem(
                        rs.getString("ItemName"),
                        "", // Category not shown here
                        rs.getInt("Quantity"),
                        "", // Supplier not needed
                        0   // Total value not needed
                ));
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }

        // 🔹 Export Buttons
        Button downloadPDF = new Button("📘 Download PDF");
        downloadPDF.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20;");
        downloadPDF.setOnAction(ev -> ReportExporter.exportTableToPDF(
                stage,
                table,
                "📦 Top 5 Most Stocked Items Report"
        ));

        Button downloadCSV = new Button("📄 Download CSV");
        downloadCSV.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20;");
        downloadCSV.setOnAction(ev -> ReportExporter.exportTableToCSV(
                stage,
                table,
                "📦 Top 5 Most Stocked Items Report"
        ));

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #37474F; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> stage.close());

        HBox buttonBox = new HBox(15, downloadPDF, downloadCSV, closeBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(20, table, buttonBox);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(18));
        layout.setStyle("""
        -fx-background-color: linear-gradient(to bottom right, #FFF3E0, #E8F5E9);
        -fx-background-radius: 12;
    """);

        Scene scene = new Scene(layout, 620, 520);
        stage.setScene(scene);
        stage.show();
    }


    // ------------------- 8. Utilities -------------------
    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setPrefWidth(160);
        String base = "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 8 12 8 12;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", -18%); -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 8 12 8 12;"));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.show();
    }
}
