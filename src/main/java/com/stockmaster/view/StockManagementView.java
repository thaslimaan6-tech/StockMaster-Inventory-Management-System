
package com.stockmaster.view;

import com.stockmaster.dao.StockManagementDAO;
import com.stockmaster.model.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class StockManagementView {

    private final StockManagementDAO stockDAO =
            new StockManagementDAO();

    private final TableView<Product> stockTable =
            new TableView<>();

    private final ObservableList<Product> stockList =
            FXCollections.observableArrayList();

    private final Label totalProductsLabel = new Label("0");
    private final Label lowStockLabel = new Label("0");
    private final Label outOfStockLabel = new Label("0");
    private final Label inventoryValueLabel = new Label("₹0.00");

    private final Label statusLabel = new Label();

    // MAIN VIEW
    public Parent getView() {

        VBox page = new VBox(20);

        page.setPadding(new Insets(25));

        page.setStyle("-fx-background-color: #f4f7fb;");

        // HEADING
        Label heading = new Label("Stock Management");

        heading.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Monitor inventory levels, low stock and available products."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        // SUMMARY CARDS
        HBox summaryCards = new HBox(15);

        summaryCards.setAlignment(Pos.CENTER);

        VBox totalCard = createCard(
                "Total Products",
                totalProductsLabel,
                "#2563eb"
        );

        VBox lowCard = createCard(
                "Low Stock Products",
                lowStockLabel,
                "#ea580c"
        );

        VBox outCard = createCard(
                "Out of Stock",
                outOfStockLabel,
                "#dc2626"
        );

        VBox valueCard = createCard(
                "Inventory Value",
                inventoryValueLabel,
                "#16a34a"
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(lowCard, Priority.ALWAYS);
        HBox.setHgrow(outCard, Priority.ALWAYS);
        HBox.setHgrow(valueCard, Priority.ALWAYS);

        summaryCards.getChildren().addAll(
                totalCard,
                lowCard,
                outCard,
                valueCard
        );

        // REFRESH BUTTON
        Button refreshButton = createButton(
                "Refresh Stock",
                "#2563eb"
        );

        refreshButton.setOnAction(e -> loadStock());

        HBox actionBox = new HBox(refreshButton);

        actionBox.setAlignment(Pos.CENTER_LEFT);

        // INVENTORY TABLE
        configureTable();

        Label tableHeading = new Label("Current Inventory");

        tableHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #475569;"
        );

        VBox tableCard = new VBox(
                12,
                tableHeading,
                stockTable,
                statusLabel
        );

        VBox.setVgrow(stockTable, Priority.ALWAYS);

        // LEGEND
        Label legend = new Label(
                "Legend:  Green = Normal Stock    " +
                "Orange = Low Stock    " +
                "Red = Out of Stock"
        );

        legend.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #475569;"
        );

        page.getChildren().addAll(
                heading,
                subtitle,
                summaryCards,
                actionBox,
                tableCard,
                legend
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(page);

        scroll.setFitToWidth(true);

        scroll.setStyle(
                "-fx-background: #f4f7fb;"
        );

        loadStock();

        return scroll;
    }

    // SUMMARY CARD DESIGN
    private VBox createCard(
            String title,
            Label value,
            String color) {

        Label heading = new Label(title);

        heading.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        value.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";"
        );

        VBox card = new VBox(15, heading, value);

        card.setPadding(new Insets(20));

        card.setMinHeight(105);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        return card;
    }

    // BUTTON DESIGN
    private Button createButton(
            String text,
            String color) {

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

    // CONFIGURE INVENTORY TABLE
    private void configureTable() {

        TableColumn<Product, Integer> idColumn =
                new TableColumn<>("Product ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("productId")
        );

        TableColumn<Product, String> nameColumn =
                new TableColumn<>("Product Name");

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("productName")
        );

        TableColumn<Product, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        TableColumn<Product, Integer> quantityColumn =
                new TableColumn<>("Available Quantity");

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        TableColumn<Product, Integer> reorderColumn =
                new TableColumn<>("Reorder Level");

        reorderColumn.setCellValueFactory(
                new PropertyValueFactory<>("reorderLevel")
        );

        TableColumn<Product, BigDecimal> priceColumn =
                new TableColumn<>("Unit Price");

        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("price")
        );

        TableColumn<Product, String> statusColumn =
                new TableColumn<>("Stock Status");

        statusColumn.setCellValueFactory(data -> {

            Product product = data.getValue();

            String status;

            if (product.getQuantity() == 0) {
                status = "OUT OF STOCK";

            } else if (product.getQuantity()
                    <= product.getReorderLevel()) {

                status = "LOW STOCK";

            } else {
                status = "NORMAL";
            }

            return new javafx.beans.property.SimpleStringProperty(
                    status
            );
        });

        stockTable.getColumns().addAll(
                idColumn,
                nameColumn,
                categoryColumn,
                quantityColumn,
                reorderColumn,
                priceColumn,
                statusColumn
        );

        stockTable.setItems(stockList);

        stockTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        stockTable.setPrefHeight(400);

        stockTable.setPlaceholder(
                new Label("No inventory products available.")
        );

        // HIGHLIGHT STOCK CONDITIONS
        stockTable.setRowFactory(tv -> {

            TableRow<Product> row = new TableRow<>();

            row.itemProperty().addListener(
                    (obs, oldProduct, product) -> {

                if (product == null) {
                    row.setStyle("");

                } else if (product.getQuantity() == 0) {

                    row.setStyle(
                            "-fx-background-color: #fee2e2;"
                    );

                } else if (product.getQuantity()
                        <= product.getReorderLevel()) {

                    row.setStyle(
                            "-fx-background-color: #ffedd5;"
                    );

                } else {

                    row.setStyle("");
                }
            });

            return row;
        });
    }

    // LOAD STOCK DATA
    private void loadStock() {

        try {

            List<Product> products =
                    stockDAO.getAllStock();

            List<Product> lowStock =
                    stockDAO.getLowStockProducts();

            List<Product> outOfStock =
                    stockDAO.getOutOfStockProducts();

            stockList.setAll(products);

            // UPDATE SUMMARY
            totalProductsLabel.setText(
                    String.valueOf(
                            stockDAO.getTotalProductCount()
                    )
            );

            lowStockLabel.setText(
                    String.valueOf(lowStock.size())
            );

            outOfStockLabel.setText(
                    String.valueOf(outOfStock.size())
            );

            // CALCULATE TOTAL INVENTORY VALUE
            BigDecimal inventoryValue = BigDecimal.ZERO;

            for (Product product : products) {

                BigDecimal productValue =
                        product.getPrice().multiply(
                                BigDecimal.valueOf(
                                        product.getQuantity()
                                )
                        );

                inventoryValue =
                        inventoryValue.add(productValue);
            }

            inventoryValueLabel.setText(
                    "₹" + inventoryValue.setScale(
                            2,
                            java.math.RoundingMode.HALF_UP
                    )
            );

            statusLabel.setText(
                    "Inventory loaded successfully. Total records: "
                    + products.size()
            );

        } catch (Exception e) {

            showError(
                    "Unable to load inventory",
                    e
            );
        }
    }

    // ERROR MESSAGE
    private void showError(
            String message,
            Exception exception) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("StockMaster Error");

        alert.setHeaderText(message);

        alert.setContentText(
                exception.getMessage()
        );

        alert.showAndWait();

        exception.printStackTrace();
    }
}
