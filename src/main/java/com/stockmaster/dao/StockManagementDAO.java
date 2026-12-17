
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockManagementDAO {

    // 1. VIEW ALL STOCK
    public List<Product> getAllStock() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    // 2. VIEW LOW STOCK PRODUCTS
    public List<Product> getLowStockProducts()
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                     "WHERE quantity > 0 " +
                     "AND quantity <= reorder_level " +
                     "ORDER BY quantity ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    // 3. VIEW OUT OF STOCK PRODUCTS
    public List<Product> getOutOfStockProducts()
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                     "WHERE quantity = 0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    // 4. GET TOTAL PRODUCT COUNT
    public int getTotalProductCount() throws SQLException {

        String sql = "SELECT COUNT(*) FROM products";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // 5. MAP DATABASE RECORD TO PRODUCT OBJECT
    private Product mapProduct(ResultSet rs)
            throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getInt("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setCategory(rs.getString("category"));
        product.setDescription(rs.getString("description"));
        product.setQuantity(rs.getInt("quantity"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setReorderLevel(rs.getInt("reorder_level"));

        int supplierId = rs.getInt("supplier_id");

        product.setSupplierId(
            rs.wasNull() ? null : supplierId
        );

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            product.setCreatedAt(timestamp.toLocalDateTime());
        }

        return product;
    }
}
