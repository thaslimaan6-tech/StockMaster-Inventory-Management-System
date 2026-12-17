
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // 1. ADD PRODUCT
    public void addProduct(Product product) throws SQLException {

        String sql = "INSERT INTO products " +
                "(product_name, category, description, quantity, " +
                "price, reorder_level, supplier_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setString(2, product.getCategory());
            ps.setString(3, product.getDescription());
            ps.setInt(4, product.getQuantity());
            ps.setBigDecimal(5, product.getPrice());
            ps.setInt(6, product.getReorderLevel());

            if (product.getSupplierId() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, product.getSupplierId());
            }

            ps.executeUpdate();
        }
    }

    // 2. VIEW ALL PRODUCTS
    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    // 3. UPDATE PRODUCT
    public void updateProduct(Product product) throws SQLException {

        String sql = "UPDATE products SET " +
                "product_name=?, category=?, description=?, " +
                "quantity=?, price=?, reorder_level=?, supplier_id=? " +
                "WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setString(2, product.getCategory());
            ps.setString(3, product.getDescription());
            ps.setInt(4, product.getQuantity());
            ps.setBigDecimal(5, product.getPrice());
            ps.setInt(6, product.getReorderLevel());

            if (product.getSupplierId() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, product.getSupplierId());
            }

            ps.setInt(8, product.getProductId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product not found.");
            }
        }
    }

    // 4. DELETE PRODUCT
    public void deleteProduct(int productId) throws SQLException {

        String sql = "DELETE FROM products WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product not found.");
            }
        }
    }

    // 5. SEARCH PRODUCTS
    public List<Product> searchProducts(String keyword)
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                "WHERE product_name LIKE ? OR category LIKE ? " +
                "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        }

        return products;
    }

    // 6. FIND LOW-STOCK PRODUCTS
    public List<Product> getLowStockProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products " +
                "WHERE quantity <= reorder_level " +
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

    // CONVERT DATABASE RECORD INTO PRODUCT OBJECT
    private Product mapProduct(ResultSet rs) throws SQLException {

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
