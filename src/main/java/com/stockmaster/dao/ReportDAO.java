
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class ReportDAO {

    // 1. SALES REPORT
    public List<Map<String, Object>> getSalesReport(
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        validateDates(startDate, endDate);

        String sql =
                "SELECT s.sale_id, s.sale_date, " +
                "s.total_amount, " +
                "COUNT(si.sale_item_id) AS item_count " +
                "FROM sales s " +
                "LEFT JOIN sale_items si " +
                "ON s.sale_id = si.sale_id " +
                "WHERE s.sale_date >= ? " +
                "AND s.sale_date < ? " +
                "GROUP BY s.sale_id, s.sale_date, s.total_amount " +
                "ORDER BY s.sale_date DESC";

        return fetchDateRows(sql, startDate, endDate);
    }

    // 2. PURCHASE REPORT
    public List<Map<String, Object>> getPurchaseReport(
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        validateDates(startDate, endDate);

        String sql =
                "SELECT p.purchase_id, " +
                "p.purchase_date, " +
                "s.supplier_name, " +
                "p.total_amount, " +
                "COUNT(pi.purchase_item_id) AS item_count " +
                "FROM purchases p " +
                "LEFT JOIN suppliers s " +
                "ON p.supplier_id = s.supplier_id " +
                "LEFT JOIN purchase_items pi " +
                "ON p.purchase_id = pi.purchase_id " +
                "WHERE p.purchase_date >= ? " +
                "AND p.purchase_date < ? " +
                "GROUP BY p.purchase_id, p.purchase_date, " +
                "s.supplier_name, p.total_amount " +
                "ORDER BY p.purchase_date DESC";

        return fetchDateRows(sql, startDate, endDate);
    }

    // 3. INVENTORY REPORT
    public List<Map<String, Object>> getInventoryReport()
            throws SQLException {

        String sql =
                "SELECT product_id, product_name, category, " +
                "quantity, reorder_level, price, " +
                "(quantity * price) AS inventory_value, " +
                "CASE " +
                "WHEN quantity = 0 THEN 'OUT OF STOCK' " +
                "WHEN quantity <= reorder_level THEN 'LOW STOCK' " +
                "ELSE 'NORMAL' " +
                "END AS stock_status " +
                "FROM products " +
                "ORDER BY product_name";

        return fetchRows(sql);
    }

    // 4. SALES SUMMARY
    public Map<String, Object> getSalesSummary(
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        validateDates(startDate, endDate);

        String sql =
                "SELECT COUNT(*) AS transaction_count, " +
                "COALESCE(SUM(total_amount), 0) AS total_amount " +
                "FROM sales " +
                "WHERE sale_date >= ? AND sale_date < ?";

        return fetchSummary(sql, startDate, endDate);
    }

    // 5. PURCHASE SUMMARY
    public Map<String, Object> getPurchaseSummary(
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        validateDates(startDate, endDate);

        String sql =
                "SELECT COUNT(*) AS transaction_count, " +
                "COALESCE(SUM(total_amount), 0) AS total_amount " +
                "FROM purchases " +
                "WHERE purchase_date >= ? AND purchase_date < ?";

        return fetchSummary(sql, startDate, endDate);
    }

    // 6. COMMON DATABASE QUERY
    private List<Map<String, Object>> fetchRows(String sql)
            throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metadata = rs.getMetaData();

            int columns = metadata.getColumnCount();

            while (rs.next()) {

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columns; i++) {

                    row.put(
                            metadata.getColumnLabel(i),
                            rs.getObject(i)
                    );
                }

                rows.add(row);
            }
        }

        return rows;
    }

    // 7. DATE FILTER QUERY
    private List<Map<String, Object>> fetchDateRows(
            String sql,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(
                    1,
                    Timestamp.valueOf(startDate.atStartOfDay())
            );

            ps.setTimestamp(
                    2,
                    Timestamp.valueOf(endDate.plusDays(1).atStartOfDay())
            );

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();

                int columns = metadata.getColumnCount();

                while (rs.next()) {

                    Map<String, Object> row =
                            new LinkedHashMap<>();

                    for (int i = 1; i <= columns; i++) {

                        row.put(
                                metadata.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }

                    rows.add(row);
                }
            }
        }

        return rows;
    }

    // 8. FETCH SUMMARY
    private Map<String, Object> fetchSummary(
            String sql,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        Map<String, Object> summary = new LinkedHashMap<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(
                    1,
                    Timestamp.valueOf(startDate.atStartOfDay())
            );

            ps.setTimestamp(
                    2,
                    Timestamp.valueOf(endDate.plusDays(1).atStartOfDay())
            );

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    summary.put(
                            "transaction_count",
                            rs.getInt("transaction_count")
                    );

                    summary.put(
                            "total_amount",
                            rs.getBigDecimal("total_amount")
                    );
                }
            }
        }

        return summary;
    }

    // 9. VALIDATE DATE RANGE
    private void validateDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required."
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }
    }
}
