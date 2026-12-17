
package com.stockmaster.view;

import com.stockmaster.dao.ProductDAO;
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
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class ProductView {

    private final ProductDAO productDAO = new ProductDAO();

    private final TableView<Product> table = new TableView<>();

    private final TextField nameField = new TextField();
    private final TextField categoryField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField priceField = new TextField();
    private final TextField reorderField = new TextField();
    private final TextField supplierField = new TextField();

    private final TextArea descriptionField = new TextArea();

    private final TextField searchField = new TextField();

    private final Label statusLabel = new Label();

    private final ObservableList<Product> productList =
            FXCollections.observableArrayList();

    public Parent getView() {

        BorderPane page = new BorderPane();

        page.setPadding(new Insets(25));

        page.setStyle("-fx-background-color: #f4f7fb;");

        VBox content = new VBox(20);

        Label heading = new Label("Product Management");

        heading.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Add, update, search and manage inventory products."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        // SEARCH SECTION
        HBox searchBox = new HBox(10);

        searchBox.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Search by product name or category");

        searchField.setPrefWidth(320);

        Button searchButton = createButton(
                "Search", "#2563eb"
        );

        Button refreshButton = createButton(
                "Refresh", "#475569"
        );

        searchButton.setOnAction(e -> searchProducts());

        searchField.setOnAction(e -> searchProducts());

        refreshButton.setOnAction(e -> {
            searchField.clear();
            loadProducts();
        });

        searchBox.getChildren().addAll(
                searchField,
                searchButton,
                refreshButton
        );

        // PRODUCT ENTRY FORM
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(12);

        form.setPadding(new Insets(20));

        form.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        nameField.setPromptText("Enter product name");
        categoryField.setPromptText("Enter category");
        quantityField.setPromptText("Enter quantity");
        priceField.setPromptText("Enter price");
        reorderField.setPromptText("Default: 10");
        supplierField.setPromptText("Optional supplier ID");

        descriptionField.setPromptText(
                "Enter product description"
        );

        descriptionField.setPrefRowCount(2);
        descriptionField.setWrapText(true);

        addField(form, "Product Name *", nameField, 0, 0);
        addField(form, "Category", categoryField, 2, 0);

        form.add(new Label("Description"), 0, 1);
        form.add(descriptionField, 1, 1, 3, 1);

        addField(form, "Quantity *", quantityField, 0, 2);
        addField(form, "Price *", priceField, 2, 2);

        addField(form, "Reorder Level", reorderField, 0, 3);
        addField(form, "Supplier ID", supplierField, 2, 3);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(categoryField, Priority.ALWAYS);
        GridPane.setHgrow(descriptionField, Priority.ALWAYS);

        // FORM BUTTONS
        HBox buttons = new HBox(12);

        buttons.setAlignment(Pos.CENTER_LEFT);

        Button addButton = createButton(
                "Add Product", "#16a34a"
        );

        Button updateButton = createButton(
                "Update Product", "#2563eb"
        );

        Button deleteButton = createButton(
                "Delete Product", "#dc2626"
        );

        Button clearButton = createButton(
                "Clear Form", "#64748b"
        );

        addButton.setOnAction(e -> addProduct());

        updateButton.setOnAction(e -> updateProduct());

        deleteButton.setOnAction(e -> deleteProduct());

        clearButton.setOnAction(e -> clearForm());

        buttons.getChildren().addAll(
                addButton,
                updateButton,
                deleteButton,
                clearButton
        );

        // PRODUCT TABLE
        configureTable();

        statusLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #475569;"
        );

        VBox formCard = new VBox(15);

        Label formTitle = new Label("Product Details");

        formTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        formCard.getChildren().addAll(
                formTitle,
                form,
                buttons
        );

        VBox tableCard = new VBox(12);

        Label tableTitle = new Label("Available Products");

        tableTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        tableCard.getChildren().addAll(
                tableTitle,
                table,
                statusLabel
        );

        content.getChildren().addAll(
                heading,
                subtitle,
                searchBox,
                formCard,
                tableCard
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #f4f7fb;");

        page.setCenter(scroll);

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {

                    if (selected != null) {
                        populateForm(selected);
                    }
                });

        loadProducts();

        return page;
    }

    // ADD FORM FIELD
    private void addField(
            GridPane grid,
            String label,
            TextField field,
            int col,
            int row) {

        grid.add(new Label(label), col, row);
        grid.add(field, col + 1, row);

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

    // TABLE CONFIGURATION
    private void configureTable() {

        TableColumn<Product, Integer> idColumn =
                new TableColumn<>("ID");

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
                new TableColumn<>("Quantity");

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        TableColumn<Product, BigDecimal> priceColumn =
                new TableColumn<>("Price");

        priceColumn.setCellValueFactory(
                new PropertyValueFactory<>("price")
        );

        TableColumn<Product, Integer> reorderColumn =
                new TableColumn<>("Reorder Level");

        reorderColumn.setCellValueFactory(
                new PropertyValueFactory<>("reorderLevel")
        );

        TableColumn<Product, Integer> supplierColumn =
                new TableColumn<>("Supplier ID");

        supplierColumn.setCellValueFactory(
                new PropertyValueFactory<>("supplierId")
        );

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                categoryColumn,
                quantityColumn,
                priceColumn,
                reorderColumn,
                supplierColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setItems(productList);

        table.setPlaceholder(
                new Label("No products available. Add your first product!")
        );

        // HIGHLIGHT LOW STOCK PRODUCTS
        table.setRowFactory(tv -> {

            TableRow<Product> row = new TableRow<>();

            row.itemProperty().addListener(
                    (obs, oldProduct, product) -> {

                        if (product != null &&
                                product.getQuantity() <=
                                product.getReorderLevel()) {

                            row.setStyle(
                                    "-fx-background-color: #fee2e2;"
                            );

                        } else {

                            row.setStyle("");
                        }
                    }
            );

            return row;
        });
    }

    // LOAD ALL PRODUCTS
    private void loadProducts() {

        try {

            List<Product> products =
                    productDAO.getAllProducts();

            productList.setAll(products);

            statusLabel.setText(
                    "Total products: " + products.size()
            );

        } catch (SQLException e) {

            showError("Unable to load products", e);
        }
    }

    // ADD PRODUCT
    private void addProduct() {

        try {

            Product product = readForm();

            productDAO.addProduct(product);

            showMessage(
                    "Product added successfully!"
            );

            clearForm();
            loadProducts();

        } catch (Exception e) {

            showError("Unable to add product", e);
        }
    }

    // UPDATE PRODUCT
    private void updateProduct() {

        Product selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showWarning("Please select a product to update.");

            return;
        }

        try {

            Product product = readForm();

            product.setProductId(
                    selected.getProductId()
            );

            productDAO.updateProduct(product);

            showMessage(
                    "Product updated successfully!"
            );

            clearForm();
            loadProducts();

        } catch (Exception e) {

            showError("Unable to update product", e);
        }
    }

    // DELETE PRODUCT
    private void deleteProduct() {

        Product selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {

            showWarning("Please select a product to delete.");

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Product");

        confirmation.setHeaderText(
                "Delete " + selected.getProductName() + "?"
        );

        confirmation.setContentText(
                "This action cannot be undone."
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    productDAO.deleteProduct(
                            selected.getProductId()
                    );

                    showMessage(
                            "Product deleted successfully!"
                    );

                    clearForm();
                    loadProducts();

                } catch (SQLException e) {

                    showError("Unable to delete product", e);
                }
            }
        });
    }

    // SEARCH PRODUCT
    private void searchProducts() {

        try {

            String keyword =
                    searchField.getText().trim();

            if (keyword.isEmpty()) {

                loadProducts();

                return;
            }

            List<Product> results =
                    productDAO.searchProducts(keyword);

            productList.setAll(results);

            statusLabel.setText(
                    "Search results: " + results.size()
            );

        } catch (SQLException e) {

            showError("Search failed", e);
        }
    }

    // READ AND VALIDATE FORM
    private Product readForm() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Product name is required."
            );
        }

        if (name.length() > 100) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 100 characters."
            );
        }

        String category = categoryField.getText().trim();

        if (category.length() > 50) {
            throw new IllegalArgumentException(
                    "Category cannot exceed 50 characters."
            );
        }

        String description =
                descriptionField.getText().trim();

        if (description.length() > 255) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters."
            );
        }

        int quantity = Integer.parseInt(
                quantityField.getText().trim()
        );

        int reorder = reorderField.getText().trim().isEmpty()
                ? 10
                : Integer.parseInt(
                        reorderField.getText().trim()
                );

        if (quantity < 0 || reorder < 0) {
            throw new IllegalArgumentException(
                    "Quantity and reorder level cannot be negative."
            );
        }

        BigDecimal price = new BigDecimal(
                priceField.getText().trim()
        ).setScale(2, RoundingMode.HALF_UP);

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Price must be greater than zero."
            );
        }

        if (price.precision() > 10) {
            throw new IllegalArgumentException(
                    "Price exceeds the database limit."
            );
        }

        Integer supplierId = null;

        if (!supplierField.getText().trim().isEmpty()) {

            supplierId = Integer.parseInt(
                    supplierField.getText().trim()
            );

            if (supplierId <= 0) {
                throw new IllegalArgumentException(
                        "Supplier ID must be positive."
                );
            }
        }

        return new Product(
                name,
                category.isEmpty() ? null : category,
                description.isEmpty() ? null : description,
                quantity,
                price,
                reorder,
                supplierId
        );
    }

    // FILL FORM WHEN A TABLE ROW IS SELECTED
    private void populateForm(Product product) {

        nameField.setText(product.getProductName());

        categoryField.setText(
                product.getCategory() == null
                        ? "" : product.getCategory()
        );

        descriptionField.setText(
                product.getDescription() == null
                        ? "" : product.getDescription()
        );

        quantityField.setText(
                String.valueOf(product.getQuantity())
        );

        priceField.setText(
                product.getPrice().toPlainString()
        );

        reorderField.setText(
                String.valueOf(product.getReorderLevel())
        );

        supplierField.setText(
                product.getSupplierId() == null
                        ? "" : product.getSupplierId().toString()
        );
    }

    // CLEAR FORM
    private void clearForm() {

        nameField.clear();
        categoryField.clear();
        descriptionField.clear();
        quantityField.clear();
        priceField.clear();
        reorderField.clear();
        supplierField.clear();

        table.getSelectionModel().clearSelection();
    }

    // SUCCESS MESSAGE
    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("StockMaster");

        alert.setHeaderText("Success");

        alert.setContentText(message);

        alert.showAndWait();
    }

    // WARNING MESSAGE
    private void showWarning(String message) {

        Alert alert = new Alert(
                Alert.AlertType.WARNING
        );

        alert.setTitle("StockMaster");

        alert.setHeaderText("Attention");

        alert.setContentText(message);

        alert.showAndWait();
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

        System.err.println(
                message + ": " + exception.getMessage()
        );
    }
}

