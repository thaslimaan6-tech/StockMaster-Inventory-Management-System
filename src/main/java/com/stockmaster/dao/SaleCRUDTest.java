
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleItem;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SaleCRUDTest {

    public static void main(String[] args) {

        SaleDAO saleDAO = new SaleDAO();

        try {

            int adminId = 1;
            int productId = 3;

            int originalStock;
            String productName;

            // FETCH ORIGINAL PRODUCT STOCK
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT product_name, quantity FROM products " +
                     "WHERE product_id = ?")) {

                ps.setInt(1, productId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Product not found.");
                    }

                    productName = rs.getString("product_name");
                    originalStock = rs.getInt("quantity");
                }
            }

            // VERIFY ADMIN
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT admin_id FROM admin WHERE admin_id = ?")) {

                ps.setInt(1, adminId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Admin not found.");
                    }
                }
            }

            System.out.println("DATABASE RECORDS FETCHED SUCCESSFULLY!");
            System.out.println("Admin ID: " + adminId);
            System.out.println("Product ID: " + productId);
            System.out.println("Product: " + productName);
            System.out.println("Original Stock: " + originalStock);

            if (originalStock <= 0) {
                throw new SQLException("No stock available for testing.");
            }

            int saleQuantity = Math.min(2, originalStock);

            // 1. CREATE SALE
            Sale sale = new Sale();
            sale.setAdminId(adminId);

            List<SaleItem> items = new ArrayList<>();

            items.add(new SaleItem(
                productId,
                saleQuantity,
                new BigDecimal("750.00")
            ));

            sale.setItems(items);

            int saleId = saleDAO.createSale(sale);

            System.out.println("\n1. ADD SALE: SUCCESS");
            System.out.println("Sale ID: " + saleId);

            // 2. VERIFY AUTOMATIC STOCK DEDUCTION
            int updatedStock;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT quantity FROM products WHERE product_id = ?")) {

                ps.setInt(1, productId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();
                    updatedStock = rs.getInt("quantity");
                }
            }

            System.out.println("\nSTOCK VERIFICATION");
            System.out.println("Original Stock: " + originalStock);
            System.out.println("Sold Quantity: " + saleQuantity);
            System.out.println("Updated Stock: " + updatedStock);

            if (updatedStock != originalStock - saleQuantity) {
                throw new SQLException("Stock deduction failed.");
            }

            System.out.println("2. AUTOMATIC STOCK DEDUCTION: SUCCESS");

            // 3. VERIFY SALE ITEMS
            List<SaleItem> savedItems =
                    saleDAO.getSaleItems(saleId);

            if (savedItems.size() != 1) {
                throw new SQLException("Sale item verification failed.");
            }

            System.out.println("3. SALE ITEM INSERTION: SUCCESS");

            // 4. TEST INSUFFICIENT STOCK
            Sale invalidSale = new Sale();
            invalidSale.setAdminId(adminId);

            List<SaleItem> invalidItems = new ArrayList<>();

            invalidItems.add(new SaleItem(
                productId,
                updatedStock + 1,
                new BigDecimal("750.00")
            ));

            invalidSale.setItems(invalidItems);

            boolean insufficientStockRejected = false;

            try {
                saleDAO.createSale(invalidSale);

            } catch (SQLException e) {

                insufficientStockRejected = true;

                System.out.println(
                    "\nInsufficient stock correctly rejected."
                );
            }

            if (!insufficientStockRejected) {
                throw new SQLException(
                    "Insufficient stock test failed."
                );
            }

            System.out.println("4. INSUFFICIENT STOCK CHECK: SUCCESS");

            // 5. VERIFY FAILED SALE DID NOT CHANGE STOCK
            int finalStock;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT quantity FROM products WHERE product_id = ?")) {

                ps.setInt(1, productId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();
                    finalStock = rs.getInt("quantity");
                }
            }

            if (finalStock != updatedStock) {
                throw new SQLException(
                    "Stock changed after failed sale."
                );
            }

            System.out.println("5. TRANSACTION ROLLBACK: SUCCESS");

            // 6. VIEW SALES HISTORY
            List<Sale> sales = saleDAO.getAllSales();

            if (sales.isEmpty()) {
                throw new SQLException("Sales history is empty.");
            }

            System.out.println("6. SALES HISTORY: SUCCESS");
            System.out.println("Total Sales Records: " + sales.size());

            System.out.println("\nALL SALE TESTS PASSED!");

        } catch (SQLException e) {

            System.err.println("\nSALE TEST FAILED!");
            e.printStackTrace();
        }
    }
}

