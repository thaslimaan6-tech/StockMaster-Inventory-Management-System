
package com.stockmaster.view;

import com.stockmaster.dao.ReportDAO;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.ss.usermodel.*;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class ReportView {

    private final ReportDAO reportDAO = new ReportDAO();

    private final BorderPane root = new BorderPane();

    private final ComboBox<String> reportType = new ComboBox<>();

    private final DatePicker startDate = new DatePicker();
    private final DatePicker endDate = new DatePicker();

    private final TableView<Map<String, Object>> table =
            new TableView<>();

    private final Label card1 = new Label("0");
    private final Label card2 = new Label("0");
    private final Label card3 = new Label("0");
    private final Label card4 = new Label("0");

    private final Label statusLabel = new Label("");

    public ReportView() {

        createInterface();
        loadReport();
    }

    public Parent getView() {
        return root;
    }

    // 1. CREATE INTERFACE
    private void createInterface() {

        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f3f6fb;");

        VBox main = new VBox(20);

        Label heading = new Label("Reports & Analytics");
        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172b5c;"
        );

        Label subtitle = new Label(
                "View sales, purchases and inventory reports."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #718096;"
        );

        // SUMMARY CARDS
        HBox cards = new HBox(15);

        cards.getChildren().addAll(
                createCard("Total Transactions", card1),
                createCard("Total Amount", card2),
                createCard("Total Records", card3),
                createCard("Report Status", card4)
        );

        // REPORT FILTERS
        Label filterHeading = new Label("Report Filters");

        filterHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;"
        );

        reportType.getItems().addAll(
                "Sales Report",
                "Purchase Report",
                "Inventory Report"
        );

        reportType.setValue("Sales Report");
        reportType.setPrefWidth(200);

        startDate.setValue(
                LocalDate.now().withDayOfMonth(1)
        );

        endDate.setValue(LocalDate.now());

        startDate.setPrefWidth(160);
        endDate.setPrefWidth(160);

        Button refreshButton = new Button("Generate Report");
        Button excelButton = new Button("Export to Excel");
        Button pdfButton = new Button("Export to PDF");
        excelButton.setStyle(
            "-fx-background-color: #16a34a;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;"
    );

        excelButton.setOnAction(e -> exportToExcel());
        pdfButton.setStyle(
        "-fx-background-color: #dc2626;" +
        "-fx-text-fill: white;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 20;"
    );

pdfButton.setOnAction(e -> exportToPdf());

        refreshButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;"
        );

        refreshButton.setOnAction(e -> loadReport());

        HBox filters = new HBox(
        12,
        new Label("Category:"),
        reportType,
        new Label("From:"),
        startDate,
        new Label("To:"),
        endDate,
        refreshButton,
        excelButton,
        pdfButton
    );

        filters.setAlignment(Pos.CENTER_LEFT);

        reportType.setOnAction(e -> {
            boolean inventory =
                    "Inventory Report".equals(
                            reportType.getValue()
                    );

            startDate.setDisable(inventory);
            endDate.setDisable(inventory);

            loadReport();
        });

        // TABLE
        Label tableHeading = new Label("Report Details");

        tableHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;"
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
                new Label("No report data available.")
        );

        table.setPrefHeight(400);

        statusLabel.setStyle(
                "-fx-text-fill: #64748b;" +
                "-fx-font-size: 13px;"
        );

        main.getChildren().addAll(
                heading,
                subtitle,
                cards,
                filterHeading,
                filters,
                tableHeading,
                table,
                statusLabel
        );

        root.setCenter(main);
    }

    // 2. CREATE SUMMARY CARD
    private VBox createCard(String title, Label value) {

        Label heading = new Label(title);

        heading.setStyle(
                "-fx-text-fill: #64748b;" +
                "-fx-font-size: 13px;"
        );

        value.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #2563eb;"
        );

        VBox card = new VBox(12, heading, value);

        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(100);

        HBox.setHgrow(card, Priority.ALWAYS);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        return card;
    }

    // 3. LOAD SELECTED REPORT
    private void loadReport() {

        try {

            String selected = reportType.getValue();

            if (selected == null) {
                return;
            }

            if (!"Inventory Report".equals(selected)) {

                if (startDate.getValue() == null ||
                        endDate.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Please select both dates."
                    );
                }

                if (endDate.getValue().isBefore(
                        startDate.getValue())) {

                    throw new IllegalArgumentException(
                            "End date cannot be before start date."
                    );
                }
            }

            if (selected.equals("Sales Report")) {

                loadSalesReport();

            } else if (selected.equals("Purchase Report")) {

                loadPurchaseReport();

            } else {

                loadInventoryReport();
            }

            statusLabel.setText(
                    "Report generated successfully."
            );

        } catch (Exception e) {

            showError("Report Error", e.getMessage());
        }
    }

    // 4. SALES REPORT
    private void loadSalesReport() throws Exception {

        LocalDate from = startDate.getValue();
        LocalDate to = endDate.getValue();

        List<Map<String, Object>> rows =
                reportDAO.getSalesReport(from, to);

        Map<String, Object> summary =
                reportDAO.getSalesSummary(from, to);

        setColumns(
                "sale_id",
                "sale_date",
                "total_amount",
                "item_count"
        );

        table.setItems(
                FXCollections.observableArrayList(rows)
        );

        BigDecimal amount =
                (BigDecimal) summary.get("total_amount");

        int count =
                ((Number) summary.get("transaction_count"))
                        .intValue();

        card1.setText(String.valueOf(count));
        card2.setText(formatMoney(amount));
        card3.setText(String.valueOf(rows.size()));
        card4.setText("Sales");
    }

    // 5. PURCHASE REPORT
    private void loadPurchaseReport() throws Exception {

        LocalDate from = startDate.getValue();
        LocalDate to = endDate.getValue();

        List<Map<String, Object>> rows =
                reportDAO.getPurchaseReport(from, to);

        Map<String, Object> summary =
                reportDAO.getPurchaseSummary(from, to);

        setColumns(
                "purchase_id",
                "purchase_date",
                "supplier_name",
                "total_amount",
                "item_count"
        );

        table.setItems(
                FXCollections.observableArrayList(rows)
        );

        BigDecimal amount =
                (BigDecimal) summary.get("total_amount");

        int count =
                ((Number) summary.get("transaction_count"))
                        .intValue();

        card1.setText(String.valueOf(count));
        card2.setText(formatMoney(amount));
        card3.setText(String.valueOf(rows.size()));
        card4.setText("Purchases");
    }

    // 6. INVENTORY REPORT
    private void loadInventoryReport() throws Exception {

        List<Map<String, Object>> rows =
                reportDAO.getInventoryReport();

        setColumns(
                "product_id",
                "product_name",
                "category",
                "quantity",
                "reorder_level",
                "price",
                "inventory_value",
                "stock_status"
        );

        table.setItems(
                FXCollections.observableArrayList(rows)
        );

        int lowStock = 0;
        int outOfStock = 0;

        BigDecimal inventoryValue = BigDecimal.ZERO;

        for (Map<String, Object> row : rows) {

            int quantity =
                    ((Number) row.get("quantity")).intValue();

            String status =
                    (String) row.get("stock_status");

            if ("LOW STOCK".equals(status)) {
                lowStock++;
            }

            if ("OUT OF STOCK".equals(status)) {
                outOfStock++;
            }

            BigDecimal value =
                    (BigDecimal) row.get("inventory_value");

            inventoryValue =
                    inventoryValue.add(value);
        }

        card1.setText(String.valueOf(rows.size()));
        card2.setText(String.valueOf(lowStock));
        card3.setText(String.valueOf(outOfStock));
        card4.setText(formatMoney(inventoryValue));
    }

    // 7. CREATE TABLE COLUMNS
    private void setColumns(String... fields) {

        table.getColumns().clear();

        for (String field : fields) {

            TableColumn<Map<String, Object>, Object> column =
                    new TableColumn<>(getColumnName(field));

            column.setCellValueFactory(data ->
                    new SimpleObjectProperty<>(
                            data.getValue().get(field)
                    )
            );

            column.setPrefWidth(150);

            table.getColumns().add(column);
        }
    }

    // 8. FORMAT COLUMN HEADINGS
    private String getColumnName(String field) {

        switch (field) {

            case "sale_id":
                return "Sale ID";

            case "sale_date":
                return "Sale Date";

            case "purchase_id":
                return "Purchase ID";

            case "purchase_date":
                return "Purchase Date";

            case "supplier_name":
                return "Supplier";

            case "product_id":
                return "Product ID";

            case "product_name":
                return "Product Name";

            case "category":
                return "Category";

            case "quantity":
                return "Quantity";

            case "reorder_level":
                return "Reorder Level";

            case "price":
                return "Unit Price";

            case "total_amount":
                return "Total Amount";

            case "inventory_value":
                return "Inventory Value";

            case "item_count":
                return "Item Count";

            case "stock_status":
                return "Stock Status";

            default:
                return field;
        }
    }

    // 9. FORMAT CURRENCY
    private String formatMoney(BigDecimal amount) {

        return "₹" + (amount == null
                ? "0.00"
                : amount.toPlainString());
    }

// EXPORT REPORT TO PDF
private void exportToPdf() {

    if (table.getItems().isEmpty()) {
        showError(
                "Export Error",
                "There is no report data to export."
        );
        return;
    }

    FileChooser fileChooser = new FileChooser();

    fileChooser.setTitle("Save StockMaster PDF Report");

    fileChooser.setInitialFileName(
            "StockMaster_" +
            reportType.getValue().replace(" ", "_") +
            "_" + LocalDate.now() + ".pdf"
    );

    fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                    "PDF Document (*.pdf)",
                    "*.pdf"
            )
    );

    File file = fileChooser.showSaveDialog(
            root.getScene().getWindow()
    );

    if (file == null) {
        return;
    }

    if (!file.getAbsolutePath().toLowerCase().endsWith(".pdf")) {
        file = new File(file.getAbsolutePath() + ".pdf");
    }

    try (PDDocument document = new PDDocument()) {

        // Landscape A4 page
        PDRectangle pageSize = new PDRectangle(
                PDRectangle.A4.getHeight(),
                PDRectangle.A4.getWidth()
        );

        PDType1Font regularFont =
                new PDType1Font(Standard14Fonts.FontName.HELVETICA);

        PDType1Font boldFont =
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

        int columnCount = table.getColumns().size();

        float margin = 32;
        float tableWidth = pageSize.getWidth() - (2 * margin);
        float columnWidth = tableWidth / Math.max(columnCount, 1);
        float rowHeight = 24;

        int rowIndex = 0;
        int pageNumber = 1;

        do {

            PDPage page = new PDPage(pageSize);
            document.addPage(page);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {

                float y = pageSize.getHeight() - 42;

                // REPORT TITLE
                content.beginText();
                content.setFont(boldFont, 18);
                content.newLineAtOffset(margin, y);

                content.showText(
                        pdfSafeText(
                                "STOCKMASTER - " + reportType.getValue()
                        )
                );

                content.endText();

                y -= 22;

                // REPORT DATE
                content.beginText();
                content.setFont(regularFont, 9);
                content.newLineAtOffset(margin, y);

                content.showText(
                        "Generated: " + LocalDate.now()
                );

                if (!"Inventory Report".equals(reportType.getValue())) {

                    content.showText(
                            "     Period: " +
                            startDate.getValue() +
                            " to " +
                            endDate.getValue()
                    );
                }

                content.endText();

                y -= 28;

                // TABLE HEADINGS
                content.setLineWidth(0.6f);

                for (int c = 0; c < columnCount; c++) {

                    float x = margin + (c * columnWidth);

                    content.addRect(
                            x,
                            y - rowHeight,
                            columnWidth,
                            rowHeight
                    );

                    content.stroke();

                    content.beginText();
                    content.setFont(boldFont, 8);
                    content.newLineAtOffset(x + 4, y - 15);

                    content.showText(
                            pdfFitText(
                                    table.getColumns().get(c).getText(),
                                    columnWidth - 8,
                                    8
                            )
                    );

                    content.endText();
                }

                y -= rowHeight;

                // TABLE DATA
                while (rowIndex < table.getItems().size()
                        && y - rowHeight >= 42) {

                    for (int c = 0; c < columnCount; c++) {

                        float x = margin + (c * columnWidth);

                        content.addRect(
                                x,
                                y - rowHeight,
                                columnWidth,
                                rowHeight
                        );

                        content.stroke();

                        Object value = table.getColumns()
                                .get(c)
                                .getCellData(rowIndex);

                        String cellText =
                                value == null ? "" : value.toString();

                        content.beginText();
                        content.setFont(regularFont, 7);
                        content.newLineAtOffset(x + 4, y - 15);

                        content.showText(
                                pdfFitText(
                                        cellText,
                                        columnWidth - 8,
                                        7
                                )
                        );

                        content.endText();
                    }

                    y -= rowHeight;
                    rowIndex++;
                }

                // PAGE NUMBER
                content.beginText();
                content.setFont(regularFont, 8);

                content.newLineAtOffset(
                        pageSize.getWidth() - margin - 45,
                        20
                );

                content.showText("Page " + pageNumber);
                content.endText();
            }

            pageNumber++;

        } while (rowIndex < table.getItems().size());

        // SAVE PDF
        document.save(file);

        statusLabel.setText(
                "PDF report exported successfully!"
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Export Successful");
        alert.setHeaderText("PDF Report Created");

        alert.setContentText(
                "Your report was saved to:\n" +
                file.getAbsolutePath()
        );

        alert.showAndWait();

    } catch (Exception e) {

        showError(
                "PDF Export Failed",
                e.getMessage() == null ? e.toString() : e.getMessage()
        );
    }
}


// PDF text formatting
private String pdfSafeText(String value) {

    if (value == null) {
        return "";
    }

    return value.replace("₹", "Rs.")
            .replaceAll("[^\\x20-\\x7E]", "?");
}


// Prevent text from overflowing table cells
private String pdfFitText(
        String value,
        float availableWidth,
        float fontSize
) {

    String safe = pdfSafeText(value);

    int maxCharacters = Math.max(
            3,
            (int) (availableWidth / (fontSize * 0.55f))
    );

    if (safe.length() <= maxCharacters) {
        return safe;
    }

    return safe.substring(0, maxCharacters - 3) + "...";
}

// 11. EXPORT REPORT TO EXCEL
private void exportToExcel() {

    if (table.getItems().isEmpty()) {

        showError(
                "Export Error",
                "There is no report data to export."
        );

        return;
    }

    FileChooser fileChooser = new FileChooser();

    fileChooser.setTitle("Save StockMaster Excel Report");

    fileChooser.setInitialFileName(
            "StockMaster_" +
            reportType.getValue().replace(" ", "_") +
            "_" + LocalDate.now() + ".xlsx"
    );

    fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                    "Excel Workbook (*.xlsx)",
                    "*.xlsx"
            )
    );

    File file = fileChooser.showSaveDialog(
            root.getScene().getWindow()
    );

    if (file == null) {
        return;
    }

    String path = file.getAbsolutePath();

    if (!path.toLowerCase().endsWith(".xlsx")) {
        file = new File(path + ".xlsx");
    }

    try (XSSFWorkbook workbook = new XSSFWorkbook()) {

        XSSFSheet sheet = workbook.createSheet("Report");

        // REPORT TITLE
        Row titleRow = sheet.createRow(0);

        titleRow.createCell(0).setCellValue(
                "STOCKMASTER - " + reportType.getValue()
        );

        Row dateRow = sheet.createRow(1);

        dateRow.createCell(0).setCellValue(
                "Generated: " + LocalDate.now()
        );

        // HEADER STYLE
        CellStyle headerStyle = workbook.createCellStyle();

        Font headerFont = workbook.createFont();

        headerFont.setBold(true);
        headerFont.setColor(
                IndexedColors.WHITE.getIndex()
        );

        headerStyle.setFont(headerFont);

        headerStyle.setFillForegroundColor(
                IndexedColors.DARK_BLUE.getIndex()
        );

        headerStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND
        );

        headerStyle.setAlignment(
                HorizontalAlignment.CENTER
        );

        // TABLE HEADERS
        Row headerRow = sheet.createRow(3);

        for (int c = 0; c < table.getColumns().size(); c++) {

           org.apache.poi.ss.usermodel.Cell cell =  headerRow.createCell(c);

            cell.setCellValue(
                    table.getColumns().get(c).getText()
            );

            cell.setCellStyle(headerStyle);
        }

        // TABLE DATA
        for (int i = 0; i < table.getItems().size(); i++) {

            Row excelRow = sheet.createRow(i + 4);

            for (int c = 0; c < table.getColumns().size(); c++) {

                Object value = table.getColumns()
                        .get(c)
                        .getCellData(i);

                org.apache.poi.ss.usermodel.Cell cell = excelRow.createCell(c);

                if (value != null) {
                    cell.setCellValue(value.toString());
                }
            }
        }

        // AUTOMATIC COLUMN WIDTH
        for (int c = 0; c < table.getColumns().size(); c++) {

            sheet.autoSizeColumn(c);
        }

        // SAVE FILE
        try (FileOutputStream output =
                     new FileOutputStream(file)) {

            workbook.write(output);
        }

        statusLabel.setText(
                "Excel report exported successfully!"
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Export Successful");

        alert.setHeaderText("Excel Report Created");

        alert.setContentText(
                "Your report was saved to:\n" +
                file.getAbsolutePath()
        );

        alert.showAndWait();

    } catch (Exception e) {

        showError(
                "Excel Export Failed",
                e.getMessage()
        );
    }
}


    // 10. ERROR MESSAGE
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
