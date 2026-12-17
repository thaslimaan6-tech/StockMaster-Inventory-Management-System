
package com.stockmaster.view;

import com.stockmaster.dao.SupplierDAO;
import com.stockmaster.model.Supplier;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.sql.SQLException;

public class SupplierView extends VBox {

    private final SupplierDAO dao = new SupplierDAO();

    private final ObservableList<Supplier> supplierList =
            FXCollections.observableArrayList();

    private final TableView<Supplier> table = new TableView<>();

    private final TextField nameField = new TextField();
    private final TextField contactField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField searchField = new TextField();

    private final Label statusLabel = new Label();

    private int selectedSupplierId = -1;

    public SupplierView() {

        setSpacing(15);
        setPadding(new Insets(20));

        Label heading = new Label("Supplier Management");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "Add, update, search and manage suppliers."
        );

        // SEARCH SECTION
        searchField.setPromptText("Search supplier name, contact or phone");

        Button searchButton = new Button("Search");
        Button refreshButton = new Button("Refresh");

        searchButton.setOnAction(e -> searchSuppliers());
        refreshButton.setOnAction(e -> loadSuppliers());

        HBox searchBox = new HBox(
            10, searchField, searchButton, refreshButton
        );

        // SUPPLIER FORM
        nameField.setPromptText("Enter supplier name");
        contactField.setPromptText("Enter contact person");
        phoneField.setPromptText("Enter phone number");
        emailField.setPromptText("Enter email");
        addressField.setPromptText("Enter address");

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));

        form.addRow(0, new Label("Supplier Name *"), nameField);
        form.addRow(1, new Label("Contact Person"), contactField);
        form.addRow(2, new Label("Phone"), phoneField);
        form.addRow(3, new Label("Email"), emailField);
        form.addRow(4, new Label("Address"), addressField);

        nameField.setMaxWidth(Double.MAX_VALUE);
        contactField.setMaxWidth(Double.MAX_VALUE);
        phoneField.setMaxWidth(Double.MAX_VALUE);
        emailField.setMaxWidth(Double.MAX_VALUE);
        addressField.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        ColumnConstraints col2 = new ColumnConstraints();

        col1.setPercentWidth(25);
        col2.setPercentWidth(75);

        form.getColumnConstraints().addAll(col1, col2);

        TitledPane formPane = new TitledPane(
            "Supplier Details", form
        );

        formPane.setCollapsible(false);

        // ACTION BUTTONS
        Button addButton = new Button("Add Supplier");
        Button updateButton = new Button("Update Supplier");
        Button deleteButton = new Button("Delete Supplier");
        Button clearButton = new Button("Clear Form");

        addButton.setStyle(
            "-fx-background-color: #16a34a; -fx-text-fill: white;"
        );

        updateButton.setStyle(
            "-fx-background-color: #2563eb; -fx-text-fill: white;"
        );

        deleteButton.setStyle(
            "-fx-background-color: #dc2626; -fx-text-fill: white;"
        );

        clearButton.setStyle(
            "-fx-background-color: #64748b; -fx-text-fill: white;"
        );

        addButton.setOnAction(e -> addSupplier());
        updateButton.setOnAction(e -> updateSupplier());
        deleteButton.setOnAction(e -> deleteSupplier());
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(
            10, addButton, updateButton, deleteButton, clearButton
        );

        // TABLE
        TableColumn<Supplier, Number> idCol =
                new TableColumn<>("ID");

        idCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getSupplierId()
            )
        );

        TableColumn<Supplier, String> nameCol =
                new TableColumn<>("Supplier Name");

        nameCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getSupplierName()
            )
        );

        TableColumn<Supplier, String> contactCol =
                new TableColumn<>("Contact Person");

        contactCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getContactPerson()
            )
        );

        TableColumn<Supplier, String> phoneCol =
                new TableColumn<>("Phone");

        phoneCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getPhone()
            )
        );

        TableColumn<Supplier, String> emailCol =
                new TableColumn<>("Email");

        emailCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getEmail()
            )
        );

        TableColumn<Supplier, String> addressCol =
                new TableColumn<>("Address");

        addressCol.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getAddress()
            )
        );

        table.getColumns().addAll(
            idCol, nameCol, contactCol,
            phoneCol, emailCol, addressCol
        );

        table.setItems(supplierList);
        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
            new Label("No suppliers available.")
        );

        table.getSelectionModel()
             .selectedItemProperty()
             .addListener((obs, oldValue, newValue) -> {

                 if (newValue != null) {
                     fillForm(newValue);
                 }
             });

        Label tableHeading = new Label("Available Suppliers");

        tableHeading.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        getChildren().addAll(
            heading, subtitle,
            searchBox, formPane,
            buttons, tableHeading,
            table, statusLabel
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadSuppliers();
    }

    // ADD
    private void addSupplier() {

        if (!validateForm()) return;

        try {

            Supplier supplier = getFormSupplier();

            dao.addSupplier(supplier);

            showStatus("Supplier added successfully!", "green");

            clearForm();
            loadSuppliers();

        } catch (SQLException e) {
            showError(e);
        }
    }

    // UPDATE
    private void updateSupplier() {

        if (selectedSupplierId == -1) {
            showStatus("Select a supplier first.", "red");
            return;
        }

        if (!validateForm()) return;

        try {

            Supplier supplier = getFormSupplier();

            supplier.setSupplierId(selectedSupplierId);

            dao.updateSupplier(supplier);

            showStatus("Supplier updated successfully!", "green");

            clearForm();
            loadSuppliers();

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DELETE
    private void deleteSupplier() {

        if (selectedSupplierId == -1) {
            showStatus("Select a supplier first.", "red");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Supplier");
        alert.setHeaderText("Confirm supplier deletion");
        alert.setContentText(
            "Are you sure you want to delete this supplier?"
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                dao.deleteSupplier(selectedSupplierId);

                showStatus(
                    "Supplier deleted successfully!", "green"
                );

                clearForm();
                loadSuppliers();

            } catch (SQLException e) {
                showError(e);
            }
        }
    }

    // LOAD SUPPLIERS
    private void loadSuppliers() {

        try {

            supplierList.setAll(dao.getAllSuppliers());

            showStatus(
                "Total suppliers: " + supplierList.size(),
                "#2563eb"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH
    private void searchSuppliers() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }

        try {

            supplierList.setAll(
                dao.searchSuppliers(keyword)
            );

            showStatus(
                "Search results: " + supplierList.size(),
                "#2563eb"
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    // SELECT TABLE ROW
    private void fillForm(Supplier supplier) {

        selectedSupplierId = supplier.getSupplierId();

        nameField.setText(supplier.getSupplierName());
        contactField.setText(supplier.getContactPerson());
        phoneField.setText(supplier.getPhone());
        emailField.setText(supplier.getEmail());
        addressField.setText(supplier.getAddress());
    }

    // CREATE SUPPLIER OBJECT
    private Supplier getFormSupplier() {

        return new Supplier(
            nameField.getText().trim(),
            contactField.getText().trim(),
            phoneField.getText().trim(),
            emailField.getText().trim(),
            addressField.getText().trim()
        );
    }

    // VALIDATION
    private boolean validateForm() {

        if (nameField.getText().trim().isEmpty()) {

            showStatus("Supplier name is required.", "red");
            return false;
        }

        return true;
    }

    // CLEAR
    private void clearForm() {

        nameField.clear();
        contactField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();

        table.getSelectionModel().clearSelection();

        selectedSupplierId = -1;
    }

    // STATUS
    private void showStatus(String message, String color) {

        statusLabel.setText(message);

        statusLabel.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 14px;"
        );
    }

    // ERROR
    private void showError(SQLException e) {

        showStatus("Database error: " + e.getMessage(), "red");

        e.printStackTrace();
    }
}
