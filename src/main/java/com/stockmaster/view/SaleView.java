
package com.stockmaster.view;

import com.stockmaster.dao.ProductDAO;
import com.stockmaster.dao.SaleDAO;

import com.stockmaster.model.Product;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleItem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SaleView {

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    // Temporary admin ID
    private static final int ADMIN_ID = 1;

    private final ComboBox<Product> productCombo =
            new ComboBox<>();

    private final Label stockLabel = new Label("Available Stock: -");

    private final TextField quantityField = new TextField();
    private final TextField priceField = new TextField();

    private final TableView<SaleLine> itemTable =
            new TableView<>();

    private final TableView<Sale> saleTable =
            new TableView<>();

    private final ObservableList<SaleLine> itemList =
            FXCollections.observableArrayList();

    private final ObservableList<Sale> saleList =
            FXCollections.observableArrayList();

    private final Label totalLabel = new Label("₹0.00");
    private final Label statusLabel = new Label();


    // MAIN VIEW
    public Parent getView() {

        VBox page = new VBox(20);

        page.setPadding(new Insets(25));

        page.setStyle("-fx-background-color: #f4f7fb;");


        // HEADING
        Label heading = new Label("Sales Management");

        heading.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Create sales and automatically update inventory stock."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );


        // PRODUCT SELECTION
        productCombo.setPromptText("Select Product");

        productCombo.setMaxWidth(Double.MAX_VALUE);

        productCombo.setConverter(new StringConverter<Product>() {

            @Override
            public String toString(Product product) {

                return product == null
                        ? ""
                        : product.getProductName();
            }

            @Override
            public Product fromString(String value) {
                return null;
            }
        });


        // PRODUCT SELECTION ACTION
        productCombo.setOnAction(e -> {

            Product selected = productCombo.getValue();

            if (selected != null) {

                priceField.setText(
                        selected.getPrice().toPlainString()
                );

                stockLabel.setText(
                        "Available Stock: " +
                        selected.getQuantity()
                );
            }
        });


        // FORM FIELDS
        quantityField.setPromptText("Enter quantity");

        priceField.setPromptText("Enter selling price");


        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);

        form.setPadding(new Insets(20));

        form.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );


        form.add(new Label("Product *"), 0, 0);
        form.add(productCombo, 1, 0);

        form.add(new Label("Available Stock"), 0, 1);
        form.add(stockLabel, 1, 1);

        form.add(new Label("Quantity *"), 0, 2);
        form.add(quantityField, 1, 2);

        form.add(new Label("Unit Price *"), 0, 3);
        form.add(priceField, 1, 3);


        GridPane.setHgrow(productCombo, Priority.ALWAYS);
        GridPane.setHgrow(quantityField, Priority.ALWAYS);
        GridPane.setHgrow(priceField, Priority.ALWAYS);


        // BUTTONS
        Button addButton =
                createButton("Add Item", "#16a34a");

        Button removeButton =
                createButton("Remove Item", "#dc2626");

        Button clearButton =
                createButton("Clear Items", "#64748b");


        addButton.setOnAction(e -> addItem());

        removeButton.setOnAction(e -> removeItem());

        clearButton.setOnAction(e -> clearItems());


        HBox buttons = new HBox(
                12,
                addButton,
                removeButton,
                clearButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);


        // SALE ITEM TABLE
        configureItemTable();


        // TOTAL AMOUNT
        Label totalHeading =
                new Label("Total Sale Amount:");

        totalHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        totalLabel.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #16a34a;"
        );


        HBox totalBox = new HBox(
                15,
                totalHeading,
                totalLabel
        );

        totalBox.setAlignment(Pos.CENTER_RIGHT);


        // SAVE SALE
        Button saveButton =
                createButton("Save Sale", "#2563eb");

        saveButton.setOnAction(e -> saveSale());


        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #475569;"
        );


        // SALE ENTRY CARD
        VBox entryCard = new VBox(15);

        Label entryHeading =
                new Label("Sale Details");

        entryHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );


        entryCard.getChildren().addAll(
                entryHeading,
                form,
                buttons,
                new Label("Sale Items"),
                itemTable,
                totalBox,
                saveButton,
                statusLabel
        );


        // SALE HISTORY
        Label historyHeading =
                new Label("Sales History");

        historyHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );


        configureSaleTable();


        VBox historyCard = new VBox(
                12,
                historyHeading,
                saleTable
        );

        VBox.setVgrow(saleTable, Priority.ALWAYS);


        // MAIN LAYOUT
        page.getChildren().addAll(
                heading,
                subtitle,
                entryCard,
                historyCard
        );

        VBox.setVgrow(historyCard, Priority.ALWAYS);


        ScrollPane scroll = new ScrollPane(page);

        scroll.setFitToWidth(true);

        scroll.setStyle("-fx-background: #f4f7fb;");


        loadProducts();

        loadSaleHistory();

        return scroll;
    }


    // BUTTON DESIGN
    private Button createButton(String text, String color) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16 10 16;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        return button;
    }


    // LOAD PRODUCTS
    private void loadProducts() {

        try {

            productCombo.setItems(
                    FXCollections.observableArrayList(
                            productDAO.getAllProducts()
                    )
            );

        } catch (SQLException e) {

            showError("Unable to load products", e);
        }
    }


    // CONFIGURE SALE ITEM TABLE
    private void configureItemTable() {

        TableColumn<SaleLine, String> productColumn =
                new TableColumn<>("Product");

        productColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getProduct().getProductName()
                )
        );


        TableColumn<SaleLine, Integer> quantityColumn =
                new TableColumn<>("Quantity");

        quantityColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getQuantity()
                ).asObject()
        );


        TableColumn<SaleLine, BigDecimal> priceColumn =
                new TableColumn<>("Unit Price");

        priceColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getUnitPrice()
                )
        );


        TableColumn<SaleLine, BigDecimal> subtotalColumn =
                new TableColumn<>("Subtotal");

        subtotalColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getSubtotal()
                )
        );


        itemTable.getColumns().addAll(
                productColumn,
                quantityColumn,
                priceColumn,
                subtotalColumn
        );

        itemTable.setItems(itemList);

        itemTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        itemTable.setPrefHeight(180);

        itemTable.setPlaceholder(
                new Label("No items added yet.")
        );
    }


    // ADD ITEM TO SALE CART
    private void addItem() {

        try {

            Product product = productCombo.getValue();

            if (product == null) {

                throw new IllegalArgumentException(
                        "Please select a product."
                );
            }


            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );


            BigDecimal price = new BigDecimal(
                    priceField.getText().trim()
            ).setScale(2, RoundingMode.HALF_UP);


            if (quantity <= 0) {

                throw new IllegalArgumentException(
                        "Quantity must be greater than zero."
                );
            }


            if (quantity > product.getQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock! Available stock: " +
                        product.getQuantity()
                );
            }


            if (price.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Price must be greater than zero."
                );
            }


            // PREVENT DUPLICATE PRODUCTS
            for (SaleLine line : itemList) {

                if (line.getProduct().getProductId()
                        == product.getProductId()) {

                    throw new IllegalArgumentException(
                            "Product already exists in the sale list."
                    );
                }
            }


            itemList.add(
                    new SaleLine(product, quantity, price)
            );


            updateTotal();

            quantityField.clear();

            priceField.clear();

            productCombo.getSelectionModel().clearSelection();

            stockLabel.setText("Available Stock: -");

            showStatus("Product added to sale list.", "green");


        } catch (Exception e) {

            showStatus(e.getMessage(), "red");
        }
    }


    // REMOVE SELECTED ITEM
    private void removeItem() {

        SaleLine selected =
                itemTable.getSelectionModel().getSelectedItem();


        if (selected == null) {

            showStatus("Please select an item to remove.", "red");

            return;
        }


        itemList.remove(selected);

        updateTotal();

        showStatus("Item removed successfully.", "green");
    }


    // CLEAR SALE ITEMS
    private void clearItems() {

        itemList.clear();

        updateTotal();

        showStatus("Sale items cleared.", "#64748b");
    }


    // CALCULATE TOTAL
    private void updateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (SaleLine line : itemList) {

            total = total.add(line.getSubtotal());
        }


        totalLabel.setText(
                "₹" + total.setScale(
                        2,
                        RoundingMode.HALF_UP
                )
        );
    }


    // SAVE SALE TO DATABASE
    private void saveSale() {

        if (itemList.isEmpty()) {

            showStatus("Please add at least one product.", "red");

            return;
        }


        try {

            BigDecimal total = BigDecimal.ZERO;

            List<SaleItem> saleItems = new ArrayList<>();


            for (SaleLine line : itemList) {

                total = total.add(line.getSubtotal());


                SaleItem item = new SaleItem(
                        line.getProduct().getProductId(),
                        line.getQuantity(),
                        line.getUnitPrice()
                );


                saleItems.add(item);
            }


            Sale sale = new Sale(
                    ADMIN_ID,
                    total
            );

            sale.setItems(saleItems);


            int saleId = saleDAO.createSale(sale);


            showMessage(
                    "Sale saved successfully!\n" +
                    "Sale ID: " + saleId +
                    "\nTotal Amount: ₹" + total +
                    "\nInventory stock updated successfully."
            );


            clearItems();

            loadProducts();

            loadSaleHistory();


        } catch (Exception e) {

            showError("Unable to save sale", e);
        }
    }


    // CONFIGURE SALE HISTORY TABLE
    private void configureSaleTable() {

        TableColumn<Sale, Integer> idColumn =
                new TableColumn<>("Sale ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("saleId")
        );


        TableColumn<Sale, Integer> adminColumn =
                new TableColumn<>("Admin ID");

        adminColumn.setCellValueFactory(
                new PropertyValueFactory<>("adminId")
        );


        TableColumn<Sale, BigDecimal> amountColumn =
                new TableColumn<>("Total Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount")
        );


        saleTable.getColumns().addAll(
                idColumn,
                adminColumn,
                amountColumn
        );

        saleTable.setItems(saleList);

        saleTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        saleTable.setPrefHeight(200);

        saleTable.setPlaceholder(
                new Label("No sales available.")
        );
    }


    // LOAD SALE HISTORY
    private void loadSaleHistory() {

        try {

            saleList.setAll(
                    saleDAO.getAllSales()
            );

        } catch (SQLException e) {

            showError("Unable to load sales history", e);
        }
    }


    // STATUS MESSAGE
    private void showStatus(String message, String color) {

        statusLabel.setText(message);

        statusLabel.setStyle(
                "-fx-text-fill: " + color + ";" +
                "-fx-font-size: 14px;"
        );
    }


    // SUCCESS ALERT
    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("StockMaster");

        alert.setHeaderText("Sale Successful");

        alert.setContentText(message);

        alert.showAndWait();
    }


    // ERROR ALERT
    private void showError(String message, Exception e) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("StockMaster Error");

        alert.setHeaderText(message);

        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }


    // SALE CART ITEM
    private static class SaleLine {

        private final Product product;

        private final int quantity;

        private final BigDecimal unitPrice;


        public SaleLine(
                Product product,
                int quantity,
                BigDecimal unitPrice) {

            this.product = product;

            this.quantity = quantity;

            this.unitPrice = unitPrice;
        }


        public Product getProduct() {
            return product;
        }


        public int getQuantity() {
            return quantity;
        }


        public BigDecimal getUnitPrice() {
            return unitPrice;
        }


        public BigDecimal getSubtotal() {

            return unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );
        }
    }
}
