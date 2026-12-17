package com.stockmaster;

import com.stockmaster.database.DBConnection;
import com.stockmaster.view.ProductView;
import com.stockmaster.view.SupplierView;
import com.stockmaster.view.PurchaseView;
import com.stockmaster.view.SaleView;
import com.stockmaster.view.StockManagementView;
import com.stockmaster.view.ReportView;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Main extends Application {

    private BorderPane root;
    private Label databaseStatus;

    @Override
    public void start(Stage stage) {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f7fb;");

        root.setLeft(createSidebar());
        root.setTop(createHeader());
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("StockMaster - Inventory Management System");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    // LEFT NAVIGATION SIDEBAR
    private VBox createSidebar() {

        VBox sidebar = new VBox(18);
        sidebar.setPadding(new Insets(25, 15, 25, 15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #172554;");

        Label logo = new Label("StockMaster");
        logo.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label menuTitle = new Label("MAIN MENU");
        menuTitle.setStyle(
                "-fx-text-fill: #93c5fd;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        Button dashboard = createNavButton("Dashboard");
        Button products = createNavButton("Products");
        Button suppliers = createNavButton("Suppliers");
        Button purchases = createNavButton("Purchases");
        Button sales = createNavButton("Sales");
        Button stock = createNavButton("Stock Management");
        Button reports = createNavButton("Reports");

        dashboard.setOnAction(e -> root.setCenter(createDashboard()));
        products.setOnAction(e -> root.setCenter(new ProductView().getView()));
        suppliers.setOnAction(e -> root.setCenter(new SupplierView()));
        purchases.setOnAction(e -> root.setCenter(new PurchaseView().getView()));
        sales.setOnAction(e -> root.setCenter(new SaleView().getView()));
        stock.setOnAction(e -> root.setCenter(new StockManagementView().getView()));
        reports.setOnAction(e -> root.setCenter(new ReportView().getView()));

        sidebar.getChildren().addAll(
                logo, menuTitle, dashboard, products, suppliers,
                purchases, sales, stock, reports
        );

        return sidebar;
    }

    // NAVIGATION BUTTON DESIGN
    private Button createNavButton(String name) {

        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12, 10, 12, 12));

        String normalStyle =
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));

        return button;
    }

    // TOP HEADER
    private HBox createHeader() {

        HBox header = new HBox();
        header.setPadding(new Insets(20, 25, 20, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #e5e7eb;" +
                "-fx-border-width: 0 0 1 0;"
        );

        Label heading = new Label("Inventory Management System");
        heading.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        databaseStatus = new Label();
        updateDatabaseStatus();

        HBox.setHgrow(heading, Priority.ALWAYS);
        header.getChildren().addAll(heading, databaseStatus);

        return header;
    }

    private void updateDatabaseStatus() {

        if (DBConnection.testConnection()) {
            databaseStatus.setText("● MySQL Connected");
            databaseStatus.setStyle(
                    "-fx-text-fill: #16a34a;" +
                    "-fx-font-size: 13px;"
            );
        } else {
            databaseStatus.setText("● Database Disconnected");
            databaseStatus.setStyle(
                    "-fx-text-fill: #dc2626;" +
                    "-fx-font-size: 13px;"
            );
        }
    }

    // DASHBOARD CONTENT
    private ScrollPane createDashboard() {

        VBox content = new VBox(22);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f4f7fb;");

        Label title = new Label("Dashboard Overview");
        title.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
                "Monitor your inventory, transactions and stock activities."
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        // REFRESH BUTTON
        Button refreshButton = new Button("Refresh Dashboard");
        refreshButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        refreshButton.setOnAction(e -> {
            updateDatabaseStatus();
            root.setCenter(createDashboard());
        });

        HBox headingRow = new HBox(15, title, refreshButton);
        headingRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);

        // SUMMARY CARDS
        String[] stats = loadDashboardStats();

        GridPane cards = new GridPane();
        cards.setHgap(18);
        cards.setVgap(18);

        cards.add(createStatCard("Total Products", stats[0], "#2563eb"), 0, 0);
        cards.add(createStatCard("Total Suppliers", stats[1], "#0891b2"), 1, 0);
        cards.add(createStatCard("Total Purchases", stats[2], "#7c3aed"), 2, 0);

        cards.add(createStatCard("Total Sales", stats[3], "#ea580c"), 0, 1);
        cards.add(createStatCard("Low Stock Products", stats[4], "#dc2626"), 1, 1);
        cards.add(createStatCard("Inventory Value", stats[5], "#16a34a"), 2, 1);

        // CHARTS
        BarChart<String, Number> transactionChart =
                createSalesPurchaseChart();

        PieChart stockChart =
                createStockDistributionChart();

        VBox transactionPanel = createChartPanel(
                "Sales vs Purchases (Last 7 Days)",
                transactionChart
        );

        VBox stockPanel = createChartPanel(
                "Stock Distribution",
                stockChart
        );

        HBox chartsRow = new HBox(18, transactionPanel, stockPanel);
        chartsRow.setAlignment(Pos.TOP_CENTER);

        HBox.setHgrow(transactionPanel, Priority.ALWAYS);
        HBox.setHgrow(stockPanel, Priority.ALWAYS);

        // LOW STOCK ALERTS
        VBox lowStockPanel = createLowStockPanel();

        Label information = new Label(
                "Welcome to StockMaster! Use the navigation menu to manage your inventory."
        );

        information.setWrapText(true);
        information.setMaxWidth(Double.MAX_VALUE);
        information.setPadding(new Insets(18));

        information.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;" +
                "-fx-text-fill: #475569;" +
                "-fx-font-size: 14px;"
        );

        content.getChildren().addAll(
                headingRow,
                subtitle,
                cards,
                chartsRow,
                lowStockPanel,
                information
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setStyle(
                "-fx-background: #f4f7fb;" +
                "-fx-background-color: #f4f7fb;"
        );

        return scrollPane;
    }

    // SUMMARY CARD DESIGN
    private VBox createStatCard(
            String heading,
            String value,
            String color) {

        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setPrefSize(245, 120);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        Label title = new Label(heading);
        title.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;"
        );

        Label number = new Label(value);
        number.setWrapText(true);

        number.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";"
        );

        card.getChildren().addAll(title, number);

        return card;
    }

    // COMMON CHART PANEL
    private VBox createChartPanel(String heading, Node chart) {

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(18));
        panel.setPrefWidth(520);
        panel.setMinWidth(350);

        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        Label title = new Label(heading);
        title.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        panel.getChildren().addAll(title, chart);
        VBox.setVgrow(chart, Priority.ALWAYS);

        return panel;
    }

    // SALES VS PURCHASES CHART FOR THE LAST SEVEN DAYS
    private BarChart<String, Number> createSalesPurchaseChart() {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Date");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (Rs.)");
        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);

        chart.setTitle("");
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setCategoryGap(12);
        chart.setBarGap(4);
        chart.setPrefHeight(300);
        chart.setMinHeight(260);

        XYChart.Series<String, Number> salesSeries =
                new XYChart.Series<>();

        salesSeries.setName("Sales");

        XYChart.Series<String, Number> purchaseSeries =
                new XYChart.Series<>();

        purchaseSeries.setName("Purchases");

        Map<LocalDate, BigDecimal> sales = new HashMap<>();
        Map<LocalDate, BigDecimal> purchases = new HashMap<>();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        LocalDate endExclusive = today.plusDays(1);

        String salesSql =
                "SELECT DATE(sale_date), COALESCE(SUM(total_amount), 0) " +
                "FROM sales WHERE sale_date >= ? AND sale_date < ? " +
                "GROUP BY DATE(sale_date)";

        String purchasesSql =
                "SELECT DATE(purchase_date), COALESCE(SUM(total_amount), 0) " +
                "FROM purchases WHERE purchase_date >= ? AND purchase_date < ? " +
                "GROUP BY DATE(purchase_date)";

        try (Connection con = DBConnection.getConnection()) {

            loadDailyAmounts(
                    con, salesSql, startDate, endExclusive, sales
            );

            loadDailyAmounts(
                    con, purchasesSql, startDate, endExclusive, purchases
            );

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd MMM");

            for (int i = 0; i < 7; i++) {

                LocalDate date = startDate.plusDays(i);
                String label = date.format(formatter);

                salesSeries.getData().add(
                        new XYChart.Data<>(
                                label,
                                sales.getOrDefault(
                                        date, BigDecimal.ZERO
                                ).doubleValue()
                        )
                );

                purchaseSeries.getData().add(
                        new XYChart.Data<>(
                                label,
                                purchases.getOrDefault(
                                        date, BigDecimal.ZERO
                                ).doubleValue()
                        )
                );
            }

        } catch (SQLException e) {

            System.err.println(
                    "Unable to load dashboard transaction chart: "
                            + e.getMessage()
            );
        }

        chart.getData().addAll(salesSeries, purchaseSeries);

        return chart;
    }

    // LOAD DAILY SALES OR PURCHASE AMOUNTS
    private void loadDailyAmounts(
            Connection con,
            String sql,
            LocalDate startDate,
            LocalDate endExclusive,
            Map<LocalDate, BigDecimal> result
    ) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endExclusive));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    java.sql.Date dateValue = rs.getDate(1);
                    BigDecimal amount = rs.getBigDecimal(2);

                    if (dateValue != null) {

                        result.put(
                                dateValue.toLocalDate(),
                                amount == null ? BigDecimal.ZERO : amount
                        );
                    }
                }
            }
        }
    }

    // STOCK DISTRIBUTION PIE CHART
    private PieChart createStockDistributionChart() {

        PieChart chart = new PieChart();

        chart.setTitle("");
        chart.setLegendVisible(true);
        chart.setLabelsVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(300);
        chart.setMinHeight(260);

        String sql =
                "SELECT " +
                "COALESCE(SUM(CASE WHEN quantity > reorder_level THEN 1 ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN quantity > 0 AND quantity <= reorder_level THEN 1 ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN quantity = 0 THEN 1 ELSE 0 END), 0) " +
                "FROM products";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                int normal = rs.getInt(1);
                int lowStock = rs.getInt(2);
                int outOfStock = rs.getInt(3);

                if (normal + lowStock + outOfStock == 0) {

                    chart.getData().add(
                            new PieChart.Data("No Products", 1)
                    );

                } else {

                    chart.getData().addAll(
                            new PieChart.Data("Normal Stock", normal),
                            new PieChart.Data("Low Stock", lowStock),
                            new PieChart.Data("Out of Stock", outOfStock)
                    );
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "Unable to load stock distribution: " + e.getMessage()
            );

            chart.getData().add(
                    new PieChart.Data("Data unavailable", 1)
            );
        }

        return chart;
    }

    // LOW STOCK ALERT PANEL
    private VBox createLowStockPanel() {

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(18));
        panel.setMaxWidth(Double.MAX_VALUE);

        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 10;"
        );

        Label heading = new Label("Low Stock Alerts");

        heading.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172554;"
        );

        panel.getChildren().add(heading);

        String sql =
                "SELECT product_name, quantity, reorder_level " +
                "FROM products " +
                "WHERE quantity > 0 AND quantity <= reorder_level " +
                "ORDER BY quantity ASC LIMIT 5";

        boolean found = false;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                found = true;

                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                int reorderLevel = rs.getInt("reorder_level");

                Label alert = new Label(
                        productName +
                        "  |  Available: " + quantity +
                        "  |  Reorder level: " + reorderLevel
                );

                alert.setWrapText(true);
                alert.setMaxWidth(Double.MAX_VALUE);
                alert.setPadding(new Insets(10));

                alert.setStyle(
                        "-fx-background-color: #fff7ed;" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: #9a3412;" +
                        "-fx-font-size: 13px;"
                );

                panel.getChildren().add(alert);
            }

        } catch (SQLException e) {

            Label error = new Label(
                    "Unable to load low-stock alerts."
            );

            error.setStyle("-fx-text-fill: #dc2626;");
            panel.getChildren().add(error);

            System.err.println(
                    "Low stock alert error: " + e.getMessage()
            );

            return panel;
        }

        if (!found) {

            Label noAlerts = new Label(
                    "All products are currently above their reorder levels."
            );

            noAlerts.setWrapText(true);

            noAlerts.setStyle(
                    "-fx-text-fill: #15803d;" +
                    "-fx-font-size: 13px;"
            );

            panel.getChildren().add(noAlerts);
        }

        return panel;
    }

    // FETCH REAL STATISTICS FROM MYSQL
    private String[] loadDashboardStats() {

        String[] stats = {
                "N/A", "N/A", "N/A",
                "N/A", "N/A", "N/A"
        };

        try (Connection con = DBConnection.getConnection()) {

            stats[0] = getCount(
                    con, "SELECT COUNT(*) FROM products"
            );

            stats[1] = getCount(
                    con, "SELECT COUNT(*) FROM suppliers"
            );

            stats[2] = getCount(
                    con, "SELECT COUNT(*) FROM purchases"
            );

            stats[3] = getCount(
                    con, "SELECT COUNT(*) FROM sales"
            );

            // LOW STOCK PRODUCTS
            stats[4] = getCount(
                    con,
                    "SELECT COUNT(*) FROM products " +
                    "WHERE quantity > 0 AND quantity <= reorder_level"
            );

            // INVENTORY VALUE
            String sql =
                    "SELECT COALESCE(SUM(quantity * price), 0) " +
                    "FROM products";

            try (PreparedStatement ps =
                         con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    NumberFormat currency =
                            NumberFormat.getCurrencyInstance(
                                    new Locale("en", "IN")
                            );

                    stats[5] = currency.format(
                            rs.getBigDecimal(1)
                    );
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "Dashboard loading error: " + e.getMessage()
            );
        }

        return stats;
    }

    // COUNT DATABASE RECORDS
    private String getCount(
            Connection con,
            String sql) throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        }

        return "0";
    }

    public static void main(String[] args) {
        launch(args);
    }
}