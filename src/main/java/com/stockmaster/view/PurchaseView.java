
package com.stockmaster.view;

import com.stockmaster.dao.ProductDAO;
import com.stockmaster.dao.SupplierDAO;
import com.stockmaster.dao.PurchaseDAO;

import com.stockmaster.model.Product;
import com.stockmaster.model.Supplier;
import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseItem;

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

public class PurchaseView {

    private final ProductDAO productDAO = new ProductDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final PurchaseDAO purchaseDAO = new PurchaseDAO();

    // Temporary admin ID from the existing test database.
    // Replace with the logged-in admin ID when authentication is added.
    private static final int ADMIN_ID = 1;

    private final ComboBox<Supplier> supplierCombo =
            new ComboBox<>();

    private final ComboBox<Product> productCombo =
            new ComboBox<>();

    private final TextField quantityField = new TextField();
    private final TextField priceField = new TextField();

    private final TableView<PurchaseLine> itemTable =
            new TableView<>();

    private final TableView<Purchase> purchaseTable =
            new TableView<>();

    private final ObservableList<PurchaseLine> itemList =
            FXCollections.observableArrayList();

    private final ObservableList<Purchase> purchaseList =
            FXCollections.observableArrayList();

    private final Label totalLabel = new Label("₹0.00");
    private final Label statusLabel = new Label();

    public Parent getView() {

        VBox page = new VBox(20);

        page.setPadding(new Insets(25));

        page.setStyle("-fx-background-color: #f4f7fb;");

        // HEADING
        Label heading = new Label("Purchase Management");

        heading.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Create purchases and automatically update inventory stock."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        // SUPPLIER SELECTION
        supplierCombo.setPromptText("Select Supplier");
        supplierCombo.setMaxWidth(Double.MAX_VALUE);

        supplierCombo.setConverter(new StringConverter<Supplier>() {

            @Override
            public String toString(Supplier supplier) {
                return supplier == null
                        ? ""
                        : supplier.getSupplierName();
            }

            @Override
            public Supplier fromString(String value) {
                return null;
            }
        });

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

        productCombo.setOnAction(e -> {

            Product selected = productCombo.getValue();

            if (selected != null) {
                priceField.setText(
                        selected.getPrice().toPlainString()
                );
            }
        });

        // FORM FIELDS
        quantityField.setPromptText("Enter quantity");
        priceField.setPromptText("Enter unit price");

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

        form.add(new Label("Supplier *"), 0, 0);
        form.add(supplierCombo, 1, 0);

        form.add(new Label("Product *"), 0, 1);
        form.add(productCombo, 1, 1);

        form.add(new Label("Quantity *"), 0, 2);
        form.add(quantityField, 1, 2);

        form.add(new Label("Unit Price *"), 0, 3);
        form.add(priceField, 1, 3);

        GridPane.setHgrow(supplierCombo, Priority.ALWAYS);
        GridPane.setHgrow(productCombo, Priority.ALWAYS);
        GridPane.setHgrow(quantityField, Priority.ALWAYS);
        GridPane.setHgrow(priceField, Priority.ALWAYS);

        // BUTTONS
        Button addItemButton =
                createButton("Add Item", "#16a34a");

        Button removeItemButton =
                createButton("Remove Item", "#dc2626");

        Button clearButton =
                createButton("Clear Items", "#64748b");

        addItemButton.setOnAction(e -> addItem());

        removeItemButton.setOnAction(e -> removeItem());

        clearButton.setOnAction(e -> clearItems());

        HBox buttons = new HBox(
                12,
                addItemButton,
                removeItemButton,
                clearButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        // PURCHASE ITEM TABLE
        configureItemTable();

        // TOTAL AMOUNT
        Label totalHeading = new Label("Total Purchase Amount:");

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

        // SAVE PURCHASE
        Button saveButton =
                createButton("Save Purchase", "#2563eb");

        saveButton.setOnAction(e -> savePurchase());

        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #475569;"
        );

        // PURCHASE ENTRY CARD
        VBox entryCard = new VBox(15);

        Label entryHeading = new Label("Purchase Details");

        entryHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        entryCard.getChildren().addAll(
                entryHeading,
                form,
                buttons,
                new Label("Purchase Items"),
                itemTable,
                totalBox,
                saveButton,
                statusLabel
        );

        // PURCHASE HISTORY
        Label historyHeading =
                new Label("Purchase History");

        historyHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        configurePurchaseTable();

        VBox historyCard = new VBox(
                12,
                historyHeading,
                purchaseTable
        );

        VBox.setVgrow(purchaseTable, Priority.ALWAYS);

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

        loadDropdowns();
        loadPurchaseHistory();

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

    // LOAD SUPPLIERS AND PRODUCTS
    private void loadDropdowns() {

        try {

            supplierCombo.setItems(
                    FXCollections.observableArrayList(
                            supplierDAO.getAllSuppliers()
                    )
            );

            productCombo.setItems(
                    FXCollections.observableArrayList(
                            productDAO.getAllProducts()
                    )
            );

        } catch (SQLException e) {

            showError("Unable to load suppliers and products", e);
        }
    }

    // CONFIGURE PURCHASE ITEM TABLE
    private void configureItemTable() {

        TableColumn<PurchaseLine, String> productColumn =
                new TableColumn<>("Product");

        productColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getProduct().getProductName()
                )
        );

        TableColumn<PurchaseLine, Integer> quantityColumn =
                new TableColumn<>("Quantity");

        quantityColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getQuantity()
                ).asObject()
        );

        TableColumn<PurchaseLine, BigDecimal> priceColumn =
                new TableColumn<>("Unit Price");

        priceColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getUnitPrice()
                )
        );

        TableColumn<PurchaseLine, BigDecimal> subtotalColumn =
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

    // ADD ITEM TO PURCHASE CART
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

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Price must be greater than zero."
                );
            }

            // Prevent adding the same product twice.
            for (PurchaseLine line : itemList) {

                if (line.getProduct().getProductId()
                        == product.getProductId()) {

                    throw new IllegalArgumentException(
                            "Product already exists in the purchase list."
                    );
                }
            }

            itemList.add(
                    new PurchaseLine(product, quantity, price)
            );

            updateTotal();

            quantityField.clear();
            priceField.clear();
            productCombo.getSelectionModel().clearSelection();

            showStatus("Product added to purchase list.", "green");

        } catch (Exception e) {

            showStatus(e.getMessage(), "red");
        }
    }

    // REMOVE SELECTED ITEM
    private void removeItem() {

        PurchaseLine selected =
                itemTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showStatus("Please select an item to remove.", "red");

            return;
        }

        itemList.remove(selected);

        updateTotal();

        showStatus("Item removed successfully.", "green");
    }

    // CLEAR PURCHASE ITEMS
    private void clearItems() {

        itemList.clear();

        updateTotal();

        showStatus("Purchase items cleared.", "#64748b");
    }

    // CALCULATE TOTAL
    private void updateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseLine line : itemList) {

            total = total.add(line.getSubtotal());
        }

        totalLabel.setText("₹" + total.setScale(
                2, RoundingMode.HALF_UP
        ));
    }

    // SAVE PURCHASE TO DATABASE
    private void savePurchase() {

        Supplier supplier = supplierCombo.getValue();

        if (supplier == null) {

            showStatus("Please select a supplier.", "red");

            return;
        }

        if (itemList.isEmpty()) {

            showStatus("Please add at least one product.", "red");

            return;
        }

        try {

            BigDecimal total = BigDecimal.ZERO;

            List<PurchaseItem> purchaseItems =
                    new ArrayList<>();

            for (PurchaseLine line : itemList) {

                total = total.add(line.getSubtotal());

                PurchaseItem item = new PurchaseItem(
                        line.getProduct().getProductId(),
                        line.getQuantity(),
                        line.getUnitPrice()
                );

                purchaseItems.add(item);
            }

            Purchase purchase = new Purchase(
                    supplier.getSupplierId(),
                    ADMIN_ID,
                    total
            );

            int purchaseId = purchaseDAO.createPurchase(
                    purchase,
                    purchaseItems
            );

            showMessage(
                    "Purchase saved successfully!\n" +
                    "Purchase ID: " + purchaseId +
                    "\nTotal Amount: ₹" + total
            );

            clearItems();

            loadDropdowns();
            loadPurchaseHistory();

        } catch (Exception e) {

            showError("Unable to save purchase", e);
        }
    }

    // CONFIGURE PURCHASE HISTORY TABLE
    private void configurePurchaseTable() {

        TableColumn<Purchase, Integer> idColumn =
                new TableColumn<>("Purchase ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("purchaseId")
        );

        TableColumn<Purchase, Integer> supplierColumn =
                new TableColumn<>("Supplier ID");

        supplierColumn.setCellValueFactory(
                new PropertyValueFactory<>("supplierId")
        );

        TableColumn<Purchase, BigDecimal> amountColumn =
                new TableColumn<>("Total Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount")
        );

        purchaseTable.getColumns().addAll(
                idColumn,
                supplierColumn,
                amountColumn
        );

        purchaseTable.setItems(purchaseList);

        purchaseTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        purchaseTable.setPrefHeight(200);

        purchaseTable.setPlaceholder(
                new Label("No purchases available.")
        );
    }

    // LOAD PURCHASE HISTORY
    private void loadPurchaseHistory() {

        try {

            purchaseList.setAll(
                    purchaseDAO.getAllPurchases()
            );

        } catch (SQLException e) {

            showError("Unable to load purchase history", e);
        }
    }

    // CLEAR PURCHASE ENTRY
    private void clearForm() {

        supplierCombo.getSelectionModel().clearSelection();
        productCombo.getSelectionModel().clearSelection();

        quantityField.clear();
        priceField.clear();

        clearItems();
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

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("StockMaster");
        alert.setHeaderText("Purchase Successful");
        alert.setContentText(message);

        alert.showAndWait();
    }

    // ERROR ALERT
    private void showError(String message, Exception e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("StockMaster Error");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }

    // PURCHASE CART ITEM
    private static class PurchaseLine {

        private final Product product;
        private final int quantity;
        private final BigDecimal unitPrice;

        public PurchaseLine(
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
