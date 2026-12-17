
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleItem;

import java.sql.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    // 1. CREATE SALE AND AUTOMATICALLY REDUCE STOCK
    public int createSale(Sale sale) throws SQLException {

        if (sale == null || sale.getItems() == null
                || sale.getItems().isEmpty()) {
            throw new SQLException("Sale must contain at least one item.");
        }

        if (sale.getAdminId() <= 0) {
            throw new SQLException("Invalid admin ID.");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (SaleItem item : sale.getItems()) {

            if (item.getQuantity() <= 0) {
                throw new SQLException("Quantity must be greater than zero.");
            }

            if (item.getUnitPrice() == null
                    || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new SQLException("Invalid unit price.");
            }

            totalAmount = totalAmount.add(item.getSubtotal());
        }

        totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);

        String saleSQL =
                "INSERT INTO sales (admin_id, total_amount) VALUES (?, ?)";

        String stockSQL =
                "UPDATE products SET quantity = quantity - ? " +
                "WHERE product_id = ? AND quantity >= ?";

        String itemSQL =
                "INSERT INTO sale_items " +
                "(sale_id, product_id, quantity, unit_price) " +
                "VALUES (?, ?, ?, ?)";

        String updateTotalSQL =
                "UPDATE sales SET total_amount = ? WHERE sale_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int saleId;

                // Insert sale record
                try (PreparedStatement ps = con.prepareStatement(
                        saleSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, sale.getAdminId());
                    ps.setBigDecimal(2, BigDecimal.ZERO);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException("Failed to create sale.");
                        }

                        saleId = rs.getInt(1);
                    }
                }

                // Process every sale item
                try (PreparedStatement stockPS =
                             con.prepareStatement(stockSQL);
                     PreparedStatement itemPS =
                             con.prepareStatement(itemSQL)) {

                    for (SaleItem item : sale.getItems()) {

                        // Reduce available stock
                        stockPS.setInt(1, item.getQuantity());
                        stockPS.setInt(2, item.getProductId());
                        stockPS.setInt(3, item.getQuantity());

                        int updatedRows = stockPS.executeUpdate();

                        if (updatedRows == 0) {
                            throw new SQLException(
                                    "Insufficient stock or product not found. "
                                    + "Product ID: " + item.getProductId()
                            );
                        }

                        // Insert sale item
                        itemPS.setInt(1, saleId);
                        itemPS.setInt(2, item.getProductId());
                        itemPS.setInt(3, item.getQuantity());
                        itemPS.setBigDecimal(4, item.getUnitPrice());

                        itemPS.executeUpdate();
                    }
                }

                // Update final sale amount
                try (PreparedStatement ps =
                             con.prepareStatement(updateTotalSQL)) {

                    ps.setBigDecimal(1, totalAmount);
                    ps.setInt(2, saleId);

                    ps.executeUpdate();
                }

                // Commit transaction
                con.commit();

                sale.setSaleId(saleId);
                sale.setTotalAmount(totalAmount);

                return saleId;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 2. VIEW ALL SALES
    public List<Sale> getAllSales() throws SQLException {

        List<Sale> sales = new ArrayList<>();

        String sql =
                "SELECT * FROM sales ORDER BY sale_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Sale sale = new Sale();

                sale.setSaleId(rs.getInt("sale_id"));
                sale.setAdminId(rs.getInt("admin_id"));
                sale.setTotalAmount(rs.getBigDecimal("total_amount"));

                Timestamp timestamp = rs.getTimestamp("sale_date");

                if (timestamp != null) {
                    sale.setSaleDate(timestamp.toLocalDateTime());
                }

                sales.add(sale);
            }
        }

        return sales;
    }

    // 3. VIEW ITEMS OF A PARTICULAR SALE
    public List<SaleItem> getSaleItems(int saleId)
            throws SQLException {

        List<SaleItem> items = new ArrayList<>();

        String sql =
                "SELECT * FROM sale_items WHERE sale_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, saleId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    SaleItem item = new SaleItem();

                    item.setSaleItemId(
                            rs.getInt("sale_item_id"));

                    item.setSaleId(
                            rs.getInt("sale_id"));

                    item.setProductId(
                            rs.getInt("product_id"));

                    item.setQuantity(
                            rs.getInt("quantity"));

                    item.setUnitPrice(
                            rs.getBigDecimal("unit_price"));

                    items.add(item);
                }
            }
        }

        return items;
    }
}
