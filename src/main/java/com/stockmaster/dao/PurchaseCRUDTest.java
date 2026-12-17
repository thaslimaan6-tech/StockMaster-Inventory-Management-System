
package com.stockmaster.dao;

import com.stockmaster.database.DBConnection;
import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class PurchaseCRUDTest {

    public static void main(String[] args) throws Exception {

        int supplierId;
        int adminId;
        int productId;
        int originalQuantity;
        BigDecimal unitPrice;

        // STEP 1: FETCH EXISTING DATABASE RECORDS
        try (Connection con = DBConnection.getConnection()) {

            // Get supplier ID
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT supplier_id FROM suppliers LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("No supplier found.");
                }

                supplierId = rs.getInt("supplier_id");
            }

            // Get admin ID
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT admin_id FROM admin LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("No admin found.");
                }

                adminId = rs.getInt("admin_id");
            }

            // Get product details
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT product_id, quantity, price " +
                    "FROM products LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("No product found.");
                }

                productId = rs.getInt("product_id");
                originalQuantity = rs.getInt("quantity");
                unitPrice = rs.getBigDecimal("price");
            }
        }

        System.out.println("DATABASE RECORDS FETCHED SUCCESSFULLY!");

        System.out.println("Supplier ID: " + supplierId);
        System.out.println("Admin ID: " + adminId);
        System.out.println("Product ID: " + productId);
        System.out.println("Original Stock: " + originalQuantity);

        // STEP 2: CREATE PURCHASE
        int purchaseQuantity = 5;

        Purchase purchase = new Purchase(
                supplierId,
                adminId,
                BigDecimal.ZERO
        );

        PurchaseItem item = new PurchaseItem(
                productId,
                purchaseQuantity,
                unitPrice
        );

        List<PurchaseItem> items = new ArrayList<>();
        items.add(item);

        PurchaseDAO dao = new PurchaseDAO();

        // STEP 3: SAVE PURCHASE AND UPDATE STOCK
        int purchaseId = dao.createPurchase(purchase, items);

        System.out.println("\n1. ADD PURCHASE: SUCCESS");
        System.out.println("Purchase ID: " + purchaseId);

        // STEP 4: VERIFY PURCHASE ITEMS
        List<PurchaseItem> savedItems =
                dao.getPurchaseItems(purchaseId);

        if (savedItems.size() != 1) {
            throw new Exception("Purchase item verification failed.");
        }

        System.out.println("2. PURCHASE ITEM: SUCCESS");

        // STEP 5: VERIFY STOCK UPDATE
        int updatedQuantity;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT quantity FROM products " +
                     "WHERE product_id = ?")) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("Product not found.");
                }

                updatedQuantity = rs.getInt("quantity");
            }
        }

        int expectedQuantity =
                originalQuantity + purchaseQuantity;

        System.out.println("\nSTOCK VERIFICATION");

        System.out.println("Original Stock: " + originalQuantity);
        System.out.println("Purchased Quantity: " + purchaseQuantity);
        System.out.println("Updated Stock: " + updatedQuantity);

        if (updatedQuantity == expectedQuantity) {

            System.out.println("\n3. AUTOMATIC STOCK UPDATE: SUCCESS");

        } else {

            throw new Exception(
                "Stock update failed. Expected: " +
                expectedQuantity + ", Actual: " + updatedQuantity
            );
        }

        // STEP 6: VERIFY PURCHASE HISTORY
        List<Purchase> purchases = dao.getAllPurchases();

        boolean found = purchases.stream()
                .anyMatch(p -> p.getPurchaseId() == purchaseId);

        if (!found) {
            throw new Exception("Purchase history verification failed.");
        }

        System.out.println("4. PURCHASE HISTORY: SUCCESS");

        System.out.println("\nALL PURCHASE TESTS PASSED!");
    }
}

