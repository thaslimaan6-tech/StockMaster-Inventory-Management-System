
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    // 1. ADD SUPPLIER
    public void addSupplier(Supplier supplier) throws SQLException {

        String sql = "INSERT INTO suppliers " +
                "(supplier_name, contact_person, phone, email, address) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, supplier.getSupplierName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getPhone());
            ps.setString(4, supplier.getEmail());
            ps.setString(5, supplier.getAddress());

            ps.executeUpdate();
        }
    }

    // 2. VIEW ALL SUPPLIERS
    public List<Supplier> getAllSuppliers() throws SQLException {

        List<Supplier> suppliers = new ArrayList<>();

        String sql = "SELECT * FROM suppliers ORDER BY supplier_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                suppliers.add(mapSupplier(rs));
            }
        }

        return suppliers;
    }

    // 3. UPDATE SUPPLIER
    public void updateSupplier(Supplier supplier) throws SQLException {

        String sql = "UPDATE suppliers SET " +
                "supplier_name=?, contact_person=?, phone=?, " +
                "email=?, address=? WHERE supplier_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, supplier.getSupplierName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getPhone());
            ps.setString(4, supplier.getEmail());
            ps.setString(5, supplier.getAddress());
            ps.setInt(6, supplier.getSupplierId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Supplier not found.");
            }
        }
    }

    // 4. DELETE SUPPLIER
    public void deleteSupplier(int supplierId) throws SQLException {

        String sql = "DELETE FROM suppliers WHERE supplier_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Supplier not found.");
            }
        }
    }

    // 5. SEARCH SUPPLIERS
    public List<Supplier> searchSuppliers(String keyword)
            throws SQLException {

        List<Supplier> suppliers = new ArrayList<>();

        String sql = "SELECT * FROM suppliers " +
                "WHERE supplier_name LIKE ? " +
                "OR contact_person LIKE ? " +
                "OR phone LIKE ? " +
                "ORDER BY supplier_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    suppliers.add(mapSupplier(rs));
                }
            }
        }

        return suppliers;
    }

    // CONVERT DATABASE RECORD INTO SUPPLIER OBJECT
    private Supplier mapSupplier(ResultSet rs) throws SQLException {

        Supplier supplier = new Supplier();

        supplier.setSupplierId(rs.getInt("supplier_id"));
        supplier.setSupplierName(rs.getString("supplier_name"));
        supplier.setContactPerson(rs.getString("contact_person"));
        supplier.setPhone(rs.getString("phone"));
        supplier.setEmail(rs.getString("email"));
        supplier.setAddress(rs.getString("address"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            supplier.setCreatedAt(timestamp.toLocalDateTime());
        }

        return supplier;
    }
}
